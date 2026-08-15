package com.smartai.assistant.ui.history

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.smartai.assistant.data.local.entity.ChatEntity
import com.smartai.assistant.data.repository.ChatRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * State holder untuk tab "Riwayat" ([com.smartai.assistant.ui.main.HistoryFragment]).
 *
 * Ini adalah pendekatan **modern** untuk memuat riwayat: `Flow` dari Room diubah menjadi
 * [LiveData] yang sadar lifecycle. Bandingkan dengan
 * [com.smartai.assistant.ui.history.HistoryActivity] yang sengaja memakai AsyncTask /
 * AsyncTaskLoader sebagai materi background task klasik — keduanya membaca tabel `chats`
 * yang sama, hanya caranya yang berbeda.
 *
 * Keunggulan pendekatan di sini:
 * - **Reaktif.** Room memancarkan list terbaru setiap kali tabel `chats` berubah, jadi
 *   riwayat langsung ikut ter-update setelah chat baru tanpa perlu memuat ulang manual.
 * - **Selamat dari rotasi.** ViewModel bertahan melewati configuration change; data tidak
 *   di-query ulang saat layar diputar.
 * - **Batal otomatis.** `viewModelScope` membatalkan coroutine saat ViewModel dibuang.
 *
 * @param repository Sumber data percakapan (Room), di-supply dari
 *   [com.smartai.assistant.di.AppContainer].
 */
class HistoryViewModel(private val repository: ChatRepository) : ViewModel() {

    /**
     * Seluruh riwayat chat dari semua sesi, terurut dari terbaru ke terlama.
     *
     * [catch] menahan error emisi Room agar UI menampilkan daftar kosong alih-alih
     * membuat aplikasi crash.
     */
    val history: LiveData<List<ChatEntity>> = repository.getAllMessages()
        .catch { e ->
            Timber.e(e, "Gagal memuat riwayat chat")
            emit(emptyList())
        }
        .asLiveData()

    /**
     * Menghapus seluruh riwayat percakapan.
     *
     * Tidak perlu memuat ulang daftar setelahnya — [history] adalah `Flow` dari Room,
     * jadi list kosong otomatis dipancarkan begitu tabelnya dikosongkan.
     */
    fun deleteAllHistory() {
        viewModelScope.launch {
            runCatching { repository.clearHistory() }
                .onFailure { Timber.e(it, "Gagal menghapus riwayat") }
        }
    }

    /**
     * Factory untuk menyuntikkan [ChatRepository] — ViewModel bawaan hanya mendukung
     * konstruktor kosong.
     */
    class Factory(private val repository: ChatRepository) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return HistoryViewModel(repository) as T
        }
    }
}
