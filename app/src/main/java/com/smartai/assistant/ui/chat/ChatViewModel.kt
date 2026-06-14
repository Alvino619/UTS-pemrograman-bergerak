package com.smartai.assistant.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.smartai.assistant.data.remote.AiService
import com.smartai.assistant.data.repository.ChatRepository
import com.smartai.assistant.domain.model.Message
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * ViewModel untuk layar chat ([ChatActivity]).
 *
 * Bertanggung jawab atas:
 * - Mengamati pesan dalam sesi aktif dari Room via [ChatRepository.observeSessionMessages].
 * - Mengirim pesan pengguna ke Room dan memicu permintaan respons ke [AiService].
 * - Mengelola status typing indicator melalui [isTyping].
 *
 * Dibuat via [Factory] agar dapat menerima dependencies yang diinjeksikan.
 * ViewModel bertahan melalui konfigurasi ulang (rotasi layar).
 *
 * @param repository Akses data percakapan melalui Room.
 * @param aiService  Layanan AI (rule-based offline).
 * @param sessionId  ID sesi percakapan aktif, diterima dari Intent extra.
 */
class ChatViewModel(
    private val repository: ChatRepository,
    private val aiService:  AiService,
    private val sessionId:  String
) : ViewModel() {

    private val _messages = MutableLiveData<List<Message>>(emptyList())

    /** Daftar pesan sesi aktif yang diperbarui otomatis saat data Room berubah. */
    val messages: LiveData<List<Message>> = _messages

    private val _isTyping = MutableLiveData(false)

    /** `true` saat AI sedang memproses respons; `false` saat selesai atau idle. */
    val isTyping: LiveData<Boolean> = _isTyping

    init {
        observeMessages()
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
     * 3. Minta respons ke [AiService] (suspend — ada delay 800ms simulasi).
     * 4. Simpan respons AI ke Room → Flow memperbarui UI otomatis.
     * 5. Sembunyikan typing indicator.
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

            // Dapatkan respons AI (delay 800ms di dalam AiService)
            val response = runCatching { aiService.getResponse(trimmed) }
                .getOrDefault("Maaf, terjadi kesalahan. Silakan coba lagi.")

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
        private val aiService:  AiService,
        private val sessionId:  String
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(ChatViewModel::class.java)) {
                "Unknown ViewModel class: ${modelClass.name}"
            }
            return ChatViewModel(repository, aiService, sessionId) as T
        }
    }
}
