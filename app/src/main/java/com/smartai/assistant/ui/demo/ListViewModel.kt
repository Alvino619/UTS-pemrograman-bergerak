package com.smartai.assistant.ui.demo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartai.assistant.data.remote.ApiResult
import com.smartai.assistant.data.repository.ItemRemoteRepository
import com.smartai.assistant.data.repository.ItemRepository
import kotlinx.coroutines.launch

/**
 * State holder untuk [ListActivity] — memindahkan pengelolaan data CRUD ([ItemRepository],
 * SQLite lokal) dan sinkronisasi REST ([ItemRemoteRepository]) keluar dari Activity, ke
 * ViewModel yang **survive configuration changes** (mis. rotasi layar). ListActivity hanya
 * perlu `observe()` state di sini, tidak perlu query ulang secara manual.
 *
 * ## LiveData vs MutableLiveData
 * Tiap state (`items`, `isLoading`, `errorMessage`, dst.) punya dua deklarasi:
 * - `_items` (privat, [MutableLiveData]) — satu-satunya cara mengubah nilainya, hanya boleh
 *   diakses dari dalam ViewModel ini (lewat `.value =`).
 * - `items` (publik, [LiveData] biasa — read-only) — yang diamati Activity/Fragment lewat
 *   `.observe()`. [LiveData] tidak punya method untuk mengubah nilai (tidak ada `.value =`),
 *   jadi meng-ekspos tipe ini "memaksa" UI hanya boleh **membaca**, bukan menulis state.
 *   Ini mencegah bug klasik: Activity mengubah data secara langsung lalu ViewModel jadi
 *   tidak tahu-menahu (state di dua tempat, gampang tidak sinkron).
 *
 * ## Pola local-first, remote best-effort
 * SQLite via [localRepository] tetap satu-satunya sumber data yang ditampilkan RecyclerView
 * ([items]). REST API ([remoteRepository]) dipakai untuk:
 * 1. [fetchFromServer] — GET data contoh dari server lalu simpan sebagai baris baru di SQLite.
 * 2. [pushCreate]/[pushUpdate]/[pushDelete] — replikasi perubahan lokal ke server di
 *    background. Gagal/tidak ada internet tidak membatalkan perubahan lokal yang sudah
 *    sukses — cukup dilaporkan lewat [syncMessage] (state terpisah dari [errorMessage]
 *    karena keduanya mewakili proses yang berbeda: CRUD lokal vs sinkronisasi server).
 */
class ListViewModel(
    private val remoteRepository: ItemRemoteRepository,
    private val localRepository: ItemRepository
) : ViewModel() {

    private val _items = MutableLiveData<List<DemoItem>>(emptyList())
    val items: LiveData<List<DemoItem>> get() = _items

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>(null)
    val errorMessage: LiveData<String?> get() = _errorMessage

    private val _isSyncing = MutableLiveData(false)
    /** `true` selama [fetchFromServer] berjalan — dipakai ListActivity untuk ProgressBar. */
    val isSyncing: LiveData<Boolean> get() = _isSyncing

    private val _syncMessage = MutableLiveData<String?>(null)
    /** Pesan hasil operasi REST terakhir (sukses/gagal) untuk ditampilkan lewat Snackbar. */
    val syncMessage: LiveData<String?> get() = _syncMessage

    private val _syncCompletedCount = MutableLiveData<Int?>(null)
    /**
     * Event sekali-pakai: jumlah item yang **berhasil** ditarik dari server.
     *
     * ListActivity memakainya sebagai pemicu untuk mengirim broadcast kustom
     * [com.smartai.assistant.receiver.SyncCompleteReceiver.ACTION_SYNC_COMPLETE].
     * ViewModel sendiri tidak boleh memanggil `sendBroadcast()` karena butuh Context —
     * mengirim broadcast adalah tugas layer Android (Activity/Service), bukan ViewModel.
     *
     * Nilai dikembalikan ke `null` lewat [onSyncCompletedHandled] agar broadcast tidak
     * terkirim ulang setiap rotasi layar.
     */
    val syncCompletedCount: LiveData<Int?> get() = _syncCompletedCount

    /** Menandai event [syncCompletedCount] sudah diproses UI. */
    fun onSyncCompletedHandled() {
        _syncCompletedCount.value = null
    }

    init {
        // Dipanggil sekali saat ViewModel pertama dibuat — TIDAK dipanggil ulang saat
        // Activity di-recreate akibat rotasi, karena instance ViewModel ini sendiri yang
        // bertahan. Activity cukup observe() [items] untuk mendapat nilai terakhir kembali.
        loadItems()
    }

    // ════════════════════════════════════════════════════════════════════════
    // CRUD lokal (SQLite via ItemRepository) — satu-satunya sumber data [items]
    // ════════════════════════════════════════════════════════════════════════

    /** READ — `SELECT * FROM item` lewat [ItemRepository.getAll], perbarui [items]. */
    fun loadItems() {
        viewModelScope.launch {
            _isLoading.value = true
            runCatching { localRepository.getAll() }
                .onSuccess { _items.value = it }
                .onFailure { _errorMessage.value = it.message ?: "Gagal memuat data." }
            _isLoading.value = false
        }
    }

    /** CREATE — insert lokal, refresh [items], lalu replikasi ke server (best-effort). */
    fun addItem(item: DemoItem, hasInternet: Boolean) {
        viewModelScope.launch {
            localRepository.insert(item)
            loadItems()
        }
        pushCreate(item, hasInternet)
    }

    /** UPDATE — update lokal, refresh [items], lalu replikasi ke server (best-effort). */
    fun updateItem(item: DemoItem, hasInternet: Boolean) {
        viewModelScope.launch {
            localRepository.update(item)
            loadItems()
        }
        pushUpdate(item, hasInternet)
    }

    /**
     * DELETE — delete lokal, refresh [items], lalu replikasi ke server (best-effort).
     *
     * Menerima [DemoItem] lengkap (bukan cuma `id: Long`) karena caller (ListActivity) sudah
     * memegangnya dari item RecyclerView yang di-tap/di-swipe — menghindari query tambahan
     * ke SQLite hanya untuk mendapatkan `nama` (pesan Snackbar) dan data buat push ke REST API.
     */
    fun deleteItem(item: DemoItem, hasInternet: Boolean) {
        viewModelScope.launch {
            localRepository.delete(item.id)
            loadItems()
        }
        pushDelete(item, hasInternet)
    }

    // ════════════════════════════════════════════════════════════════════════
    // Sinkronisasi REST (Retrofit via ItemRemoteRepository) — lihat dokumentasi kelas
    // ════════════════════════════════════════════════════════════════════════

    /** GET items dari server, lalu simpan tiap hasil sebagai baris baru di SQLite lokal. */
    fun fetchFromServer(hasInternet: Boolean) {
        if (!hasInternet) {
            _syncMessage.value = "Tidak ada koneksi internet."
            return
        }
        viewModelScope.launch {
            _isSyncing.value = true
            when (val result = remoteRepository.getItems()) {
                is ApiResult.Success -> {
                    // id = 0L -> insert sebagai baris baru (id server tidak dipakai ulang secara lokal)
                    result.data.forEach { localRepository.insert(it.copy(id = 0L)) }
                    _syncMessage.value = "${result.data.size} item dimuat dari server."
                    loadItems()

                    // Sinkronisasi selesai -> picu broadcast kustom lewat Activity
                    _syncCompletedCount.value = result.data.size
                }
                is ApiResult.Error -> _syncMessage.value = result.message
            }
            _isSyncing.value = false
        }
    }

    private fun pushCreate(item: DemoItem, hasInternet: Boolean) =
        pushChange(hasInternet) { remoteRepository.createItem(item) }

    private fun pushUpdate(item: DemoItem, hasInternet: Boolean) =
        pushChange(hasInternet) { remoteRepository.updateItem(item.id.toInt(), item) }

    private fun pushDelete(item: DemoItem, hasInternet: Boolean) =
        pushChange(hasInternet) { remoteRepository.deleteItem(item.id.toInt()) }

    private fun pushChange(hasInternet: Boolean, call: suspend () -> ApiResult<*>) {
        // Offline -> lewati diam-diam; perubahan tetap aman tersimpan di SQLite lokal.
        if (!hasInternet) return
        viewModelScope.launch {
            when (val result = call()) {
                is ApiResult.Error -> _syncMessage.value = "Sync ke server gagal: ${result.message}"
                is ApiResult.Success -> Unit // sukses -> cukup terlihat di Logcat (HttpLoggingInterceptor)
            }
        }
    }
}
