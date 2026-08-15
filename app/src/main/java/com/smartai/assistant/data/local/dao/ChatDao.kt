package com.smartai.assistant.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.smartai.assistant.data.local.entity.ChatEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) untuk tabel `chats`.
 *
 * DAO adalah antarmuka antara kode Kotlin dan database SQLite.
 * Room men-generate implementasi konkret dari interface ini secara otomatis
 * saat compile time — kita tidak perlu menulis SQL boilerplate secara manual.
 *
 * ## Threading
 * - Method `suspend` → dieksekusi di Dispatcher.IO secara otomatis oleh Room.
 * - Method yang mengembalikan [Flow] → Room memancarkan update setiap kali
 *   data berubah; pengamatan dilakukan di coroutine pemanggil.
 *
 * ## Penggunaan
 * ```kotlin
 * // Di Repository / ViewModel:
 * viewModelScope.launch {
 *     dao.insertChat(ChatEntity(message = "Halo", isUser = true, sessionId = id))
 * }
 * dao.getAllChats().collect { list -> /* update UI */ }
 * ```
 */
@Dao
interface ChatDao {

    /**
     * Menyisipkan satu pesan baru ke tabel `chats`.
     *
     * [OnConflictStrategy.REPLACE] menangani edge case di mana id duplikat
     * terjadi (meski jarang karena autoGenerate) — baris lama akan digantikan.
     *
     * @param chat Entitas pesan yang akan disimpan.
     * @return Row ID (`ROWID`) SQLite dari baris yang baru disisipkan.
     *   Berguna untuk mengonfirmasi sukses atau mendapatkan id pesan.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity): Long

    /**
     * Mengambil **semua** pesan dari seluruh sesi, terurut dari terbaru ke terlama.
     *
     * Mengembalikan [Flow] sehingga setiap perubahan pada tabel `chats`
     * (INSERT/DELETE) langsung dipancarkan ke observer tanpa perlu query ulang.
     * Cocok untuk diobservasi di HistoryActivity via `collectLatest`.
     *
     * @return [Flow]<[List]<[ChatEntity]>> terurut `timestamp DESC`.
     */
    @Query("SELECT * FROM chats ORDER BY timestamp DESC")
    fun getAllChats(): Flow<List<ChatEntity>>

    /**
     * Versi **sinkron (blocking)** dari [getAllChats] — query dijalankan pada thread
     * pemanggil dan langsung mengembalikan [List], bukan `suspend` dan bukan [Flow].
     *
     * Dibuat khusus untuk materi background task klasik yang tidak mengenal coroutine:
     * - [com.smartai.assistant.task.LoadHistoryAsyncTask] memanggilnya dari `doInBackground()`.
     * - [com.smartai.assistant.task.HistoryAsyncTaskLoader] memanggilnya dari `loadInBackground()`.
     *
     * **Peringatan:** karena blocking, Room akan melempar `IllegalStateException`
     * ("Cannot access database on the main thread") jika method ini dipanggil dari
     * main thread. Sifat itu justru dipakai sebagai bukti bahwa AsyncTask/Loader
     * benar-benar bekerja di worker thread. Untuk kode baru, pakai [getAllChats].
     *
     * @return [List]<[ChatEntity]> seluruh pesan, terurut `timestamp DESC`.
     */
    @Query("SELECT * FROM chats ORDER BY timestamp DESC")
    fun getAllChatsSync(): List<ChatEntity>

    /**
     * Mengambil semua pesan dalam satu sesi percakapan tertentu.
     *
     * Pesan diurutkan `timestamp ASC` (terlama ke terbaru) agar urutan tampil
     * di ChatActivity sesuai urutan kronologis percakapan.
     *
     * @param id Nilai `session_id` yang akan difilter (parameter `:id` di SQL).
     * @return [List]<[ChatEntity]> milik sesi [id], terurut kronologis.
     */
    @Query("SELECT * FROM chats WHERE session_id = :id ORDER BY timestamp ASC")
    suspend fun getBySession(id: String): List<ChatEntity>

    /**
     * Mengambil pesan yang **belum tersinkron** ke server (`is_synced = 0`).
     *
     * Dipanggil [com.smartai.assistant.service.ChatSyncService] lewat
     * [com.smartai.assistant.data.repository.ChatRepository.syncPendingMessages].
     * Urutan `timestamp ASC` menjaga server menerima pesan sesuai urutan percakapan.
     *
     * @return daftar pesan yang menunggu dikirim; kosong bila semua sudah tersinkron.
     */
    @Query("SELECT * FROM chats WHERE is_synced = 0 ORDER BY timestamp ASC")
    suspend fun getUnsyncedChats(): List<ChatEntity>

    /**
     * Menandai pesan sebagai sudah terkirim ke server.
     *
     * Dijalankan **setelah** server membalas sukses, bukan sebelumnya — kalau prosesnya
     * dibalik, pesan yang gagal terkirim akan dianggap tersinkron dan hilang selamanya.
     *
     * @param ids Primary key pesan yang berhasil dikirim.
     */
    @Query("UPDATE chats SET is_synced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>)

    /**
     * Menghapus **semua** baris dari tabel `chats` secara permanen.
     *
     * Dipanggil dari [ChatRepository.clearHistory] ketika user mengkonfirmasi
     * "Hapus Semua" di HistoryActivity. Operasi ini tidak dapat dibatalkan.
     */
    @Query("DELETE FROM chats")
    suspend fun deleteAll()

    /**
     * Mengamati pesan dalam satu sesi percakapan secara **reaktif** sebagai [Flow].
     *
     * Berbeda dari [getBySession] (suspend, satu-kali), method ini mengembalikan
     * [Flow] yang terus memancarkan list terbaru setiap kali ada perubahan data
     * (INSERT pesan baru). Digunakan oleh [ChatRepository.observeSessionMessages]
     * yang kemudian di-collect dari [com.smartai.assistant.ui.chat.ChatViewModel].
     *
     * Pesan diurutkan `timestamp ASC` (kronologis) agar urutan tampil di UI
     * sesuai urutan percakapan dari atas ke bawah.
     *
     * @param sessionId Nilai `session_id` pada kolom Room yang akan difilter.
     * @return [Flow]<[List]<[ChatEntity]>> milik sesi ini, terurut kronologis.
     */
    @Query("SELECT * FROM chats WHERE session_id = :sessionId ORDER BY timestamp ASC")
    fun observeBySession(sessionId: String): Flow<List<ChatEntity>>
}
