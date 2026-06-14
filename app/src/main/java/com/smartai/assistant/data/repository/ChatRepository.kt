package com.smartai.assistant.data.repository

import com.smartai.assistant.data.local.dao.ChatDao
import com.smartai.assistant.data.local.entity.ChatEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository sebagai **single source of truth** untuk data percakapan.
 *
 * Mengabstraksi detail implementasi penyimpanan (Room, Retrofit, cache) dari
 * layer ViewModel dan UseCase. ViewModel tidak perlu tahu apakah data berasal
 * dari database lokal atau jaringan — semua dikelola di sini.
 *
 * ## Arsitektur
 * ```
 * UI (Activity/Fragment)
 *     ↕ observe/collect
 * ViewModel
 *     ↕ call
 * ChatRepository          ← layer ini
 *     ↕ SQL via DAO
 * ChatDao → AppDatabase (Room / SQLite)
 * ```
 *
 * ## Penggunaan di ViewModel
 * ```kotlin
 * class ChatViewModel(private val repo: ChatRepository) : ViewModel() {
 *
 *     val messages = repo.getAllMessages()
 *         .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
 *
 *     fun send(text: String, sessionId: String) {
 *         viewModelScope.launch {
 *             repo.saveMessage(text, isUser = true, sessionId = sessionId)
 *         }
 *     }
 * }
 * ```
 *
 * @param chatDao DAO yang diinjeksikan untuk akses database lokal.
 *   Di-supply dari [com.smartai.assistant.di.AppContainer].
 */
class ChatRepository(private val chatDao: ChatDao) {

    // ══════════════════════════════════════════════════════════════════════
    // Write operations
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Menyimpan satu pesan baru ke database lokal.
     *
     * Membungkus pembuatan [ChatEntity] agar ViewModel tidak perlu tahu
     * detail struktur entitas — ViewModel cukup memberikan data primitif.
     *
     * Fungsi `suspend` → harus dipanggil dari dalam coroutine scope
     * (misalnya `viewModelScope.launch { ... }`).
     *
     * @param message Teks isi pesan yang akan disimpan. Tidak boleh kosong.
     * @param isUser `true` jika pesan dari pengguna; `false` jika dari AI.
     * @param sessionId ID sesi percakapan tempat pesan ini dikirimkan.
     * @return Row ID dari pesan yang berhasil disimpan ke SQLite.
     */
    suspend fun saveMessage(
        message:   String,
        isUser:    Boolean,
        sessionId: String
    ): Long {
        val entity = ChatEntity(
            message   = message,
            isUser    = isUser,
            sessionId = sessionId,
            timestamp = System.currentTimeMillis()
        )
        return chatDao.insertChat(entity)
    }

    // ══════════════════════════════════════════════════════════════════════
    // Read operations
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Mengambil seluruh riwayat pesan dari semua sesi sebagai reaktif [Flow].
     *
     * Room secara otomatis memancarkan daftar terbaru setiap kali ada
     * INSERT atau DELETE — UI tidak perlu polling secara manual.
     *
     * Cocok digunakan di HistoryActivity:
     * ```kotlin
     * repo.getAllMessages().collectLatest { messages ->
     *     adapter.submitList(messages)
     * }
     * ```
     *
     * @return [Flow]<[List]<[ChatEntity]>> terurut dari terbaru ke terlama.
     */
    fun getAllMessages(): Flow<List<ChatEntity>> = chatDao.getAllChats()

    /**
     * Mengambil semua pesan yang termasuk dalam satu sesi percakapan.
     *
     * Digunakan saat user membuka detail riwayat sesi tertentu dari HistoryActivity.
     * Pesan diurutkan kronologis (terlama ke terbaru) oleh DAO.
     *
     * @param sessionId ID sesi yang riwayat pesannya ingin diambil.
     * @return [List]<[ChatEntity]> milik sesi tersebut; kosong jika sesi tidak ada.
     */
    suspend fun getSessionMessages(sessionId: String): List<ChatEntity> =
        chatDao.getBySession(sessionId)

    /**
     * Mengamati pesan dalam satu sesi percakapan secara **reaktif**.
     *
     * Mengembalikan [Flow] yang memancarkan list terbaru setiap kali ada pesan
     * baru disisipkan ke sesi ini. Digunakan oleh [ChatViewModel] untuk
     * memperbarui UI secara otomatis tanpa polling manual:
     *
     * ```kotlin
     * repository.observeSessionMessages(sessionId)
     *     .catch { /* handle error */ }
     *     .collect { entities -> _messages.value = entities.map { it.toMessage() } }
     * ```
     *
     * @param sessionId ID sesi percakapan aktif yang pesannya ingin diamati.
     * @return [Flow]<[List]<[ChatEntity]>> terurut kronologis (terlama ke terbaru).
     */
    fun observeSessionMessages(sessionId: String): Flow<List<ChatEntity>> =
        chatDao.observeBySession(sessionId)

    // ══════════════════════════════════════════════════════════════════════
    // Delete operations
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Menghapus seluruh riwayat percakapan secara permanen dari database lokal.
     *
     * Dipanggil dari HistoryViewModel ketika user mengonfirmasi dialog
     * "Hapus Semua" di HistoryActivity. Flow [getAllMessages] akan otomatis
     * memancarkan list kosong setelah operasi ini selesai.
     *
     * **Peringatan:** Operasi ini tidak dapat dibatalkan (tidak ada soft-delete
     * atau recycle bin). Tampilkan konfirmasi kepada user sebelum memanggil ini.
     */
    suspend fun clearHistory() = chatDao.deleteAll()
}
