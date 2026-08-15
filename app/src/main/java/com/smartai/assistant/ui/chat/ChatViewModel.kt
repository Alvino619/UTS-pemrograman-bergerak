package com.smartai.assistant.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smartai.assistant.data.remote.ApiResult
import com.smartai.assistant.data.repository.ChatRepository
import com.smartai.assistant.domain.model.Message
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * ViewModel untuk layar chat ([ChatActivity]).
 *
 * Bertanggung jawab atas:
 * - Mengamati pesan dalam sesi aktif dari Room via [ChatRepository.observeSessionMessages].
 * - Mengirim pesan pengguna ke Room dan memicu permintaan respons AI.
 * - Mengelola status typing indicator melalui [isTyping].
 * - Menyediakan status koneksi ([connectionState]) untuk banner offline di [ChatActivity].
 *
 * Dibuat via [Factory] agar dapat menerima dependencies yang diinjeksikan.
 * ViewModel bertahan melalui konfigurasi ulang (rotasi layar).
 *
 * @param repository Akses data percakapan (Room) sekaligus gerbang koneksi + layanan AI.
 * @param sessionId  ID sesi percakapan aktif, diterima dari Intent extra.
 */
class ChatViewModel(
    private val repository: ChatRepository,
    private val sessionId:  String
) : ViewModel() {

    /**
     * Status koneksi internet perangkat.
     *
     * @property isOnline `true` bila ada internet tervalidasi.
     * @property type Jenis koneksi: "WiFi", "Seluler", atau "Tidak Ada Koneksi".
     */
    data class ConnectionState(val isOnline: Boolean, val type: String)

    private val _messages = MutableLiveData<List<Message>>(emptyList())

    /** Daftar pesan sesi aktif yang diperbarui otomatis saat data Room berubah. */
    val messages: LiveData<List<Message>> = _messages

    private val _isTyping = MutableLiveData(false)

    /** `true` saat AI sedang memproses respons; `false` saat selesai atau idle. */
    val isTyping: LiveData<Boolean> = _isTyping

    private val _connectionState = MutableLiveData<ConnectionState>()

    /**
     * Status koneksi terkini yang diamati [ChatActivity] untuk menampilkan/menyembunyikan
     * banner "Mode Offline". Diperbarui lewat [refreshConnectionStatus].
     */
    val connectionState: LiveData<ConnectionState> = _connectionState

    private val _networkNotice = MutableLiveData<String?>(null)

    /**
     * Pesan sekali-tampil (Snackbar/Toast) saat sebuah request dibatalkan karena offline —
     * isinya [ChatRepository.MESSAGE_NO_CONNECTION]. UI wajib memanggil [onNoticeShown]
     * setelah menampilkannya agar tidak muncul lagi saat rotasi layar.
     */
    val networkNotice: LiveData<String?> = _networkNotice

    init {
        observeMessages()
        refreshConnectionStatus()
    }

    // ────────────────────────────────────────────────────────────────────────────
    // Status koneksi
    // ────────────────────────────────────────────────────────────────────────────

    /**
     * Membaca ulang status koneksi dari [ChatRepository] dan memperbarui [connectionState].
     *
     * Dipanggil dari:
     * - [init] — saat layar chat pertama dibuka,
     * - `ChatActivity.onStart()` — saat kembali dari Settings/mode pesawat,
     * - saat sebuah request gagal karena offline,
     * - **nanti**: dari BroadcastReceiver `CONNECTIVITY_ACTION` (materi berikutnya),
     *   cukup panggil method yang sama.
     *
     * Nilai hanya di-set ketika benar-benar berubah, supaya observer tidak dipicu berulang.
     */
    fun refreshConnectionStatus() {
        val newState = ConnectionState(
            isOnline = repository.isOnline(),
            type     = repository.getConnectionType()
        )
        if (_connectionState.value != newState) {
            Timber.d("Status koneksi berubah → online=%s, jenis=%s", newState.isOnline, newState.type)
            _connectionState.value = newState
        }
    }

    /** Menandai [networkNotice] sudah ditampilkan agar tidak muncul dua kali. */
    fun onNoticeShown() {
        _networkNotice.value = null
    }

    /**
     * Mengamati perubahan pesan dalam sesi ini secara reaktif.
     * Flow dari Room otomatis memancarkan nilai terbaru setiap ada perubahan DB.
     */
    private fun observeMessages() {
        viewModelScope.launch {
            repository.observeSessionMessages(sessionId)
                .catch { /* emisi gagal — biarkan list kosong */ }
                .collect { entities ->
                    _messages.value = entities.map { entity ->
                        Message(
                            id         = entity.id.toString(),
                            text       = entity.message,
                            isFromUser = entity.isUser,
                            timestamp  = entity.timestamp
                        )
                    }
                }
        }
    }

    /**
     * Memproses pesan yang dikirim pengguna.
     *
     * Alur:
     * 1. Simpan pesan pengguna ke Room → Flow memperbarui UI otomatis.
     * 2. Tampilkan typing indicator.
     * 3. Minta respons lewat [ChatRepository.requestAiResponse] — yang **mengecek koneksi
     *    lebih dulu** dan langsung mengembalikan [ApiResult.Error] tanpa menyentuh jaringan
     *    bila perangkat offline.
     * 4. Bila Error: tampilkan pesannya lewat [networkNotice], perbarui banner koneksi,
     *    lalu tetap jawab memakai mesin offline ([ChatRepository.getOfflineResponse]) —
     *    persis seperti yang dijanjikan pesan error-nya.
     * 5. Simpan respons AI ke Room → Flow memperbarui UI otomatis.
     * 6. Sembunyikan typing indicator.
     *
     * @param text Teks yang diketik pengguna; diabaikan jika kosong setelah di-trim.
     */
    fun sendMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            // Simpan pesan pengguna
            repository.saveMessage(trimmed, isUser = true, sessionId = sessionId)

            // Tampilkan indikator "AI sedang mengetik"
            _isTyping.value = true

            // Minta jawaban lewat jalur online (gerbang koneksi ada di dalam repository)
            val response = when (val result = repository.requestAiResponse(trimmed)) {
                is ApiResult.Success -> result.data

                is ApiResult.Error -> {
                    // Beri tahu UI (Snackbar) + segarkan banner "Mode Offline"
                    _networkNotice.value = result.message
                    refreshConnectionStatus()

                    // Fallback offline — rule-based, tidak butuh jaringan sama sekali
                    runCatching { repository.getOfflineResponse(trimmed) }
                        .getOrDefault("Maaf, terjadi kesalahan. Silakan coba lagi.")
                }
            }

            // Simpan respons AI
            repository.saveMessage(response, isUser = false, sessionId = sessionId)

            // Sembunyikan indikator
            _isTyping.value = false
        }
    }

    // ────────────────────────────────────────────────────────────────────────────
    // Factory
    // ────────────────────────────────────────────────────────────────────────────

    /**
     * Factory untuk membuat [ChatViewModel] dengan injeksi manual.
     *
     * Diperlukan karena ViewModel default hanya mendukung konstruktor kosong.
     * Dibuat di [com.smartai.assistant.di.AppContainer] dan digunakan oleh [ChatActivity].
     */
    class Factory(
        private val repository: ChatRepository,
        private val sessionId:  String
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ChatViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return ChatViewModel(repository, sessionId) as T
        }
    }
}
