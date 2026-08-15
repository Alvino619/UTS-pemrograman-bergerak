package com.smartai.assistant.data.local.dao;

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
 *  data berubah; pengamatan dilakukan di coroutine pemanggil.
 *
 * ## Penggunaan
 * ```kotlin
 * // Di Repository / ViewModel:
 * viewModelScope.launch {
 *    dao.insertChat(ChatEntity(message = "Halo", isUser = true, sessionId = id))
 * }
 * dao.getAllChats().collect { list -> / * update UI * / }
 * ```
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\b\bg\u0018\u00002\u00020\u0001J\u000e\u0010\u0002\u001a\u00020\u0003H\u00a7@\u00a2\u0006\u0002\u0010\u0004J\u0014\u0010\u0005\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u00070\u0006H\'J\u000e\u0010\t\u001a\b\u0012\u0004\u0012\u00020\b0\u0007H\'J\u001c\u0010\n\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\u0006\u0010\u000b\u001a\u00020\fH\u00a7@\u00a2\u0006\u0002\u0010\rJ\u0014\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\b0\u0007H\u00a7@\u00a2\u0006\u0002\u0010\u0004J\u0016\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\bH\u00a7@\u00a2\u0006\u0002\u0010\u0012J\u001c\u0010\u0013\u001a\u00020\u00032\f\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00100\u0007H\u00a7@\u00a2\u0006\u0002\u0010\u0015J\u001c\u0010\u0016\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u00070\u00062\u0006\u0010\u0017\u001a\u00020\fH\'\u00a8\u0006\u0018"}, d2 = {"Lcom/smartai/assistant/data/local/dao/ChatDao;", "", "deleteAll", "", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllChats", "Lkotlinx/coroutines/flow/Flow;", "", "Lcom/smartai/assistant/data/local/entity/ChatEntity;", "getAllChatsSync", "getBySession", "id", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getUnsyncedChats", "insertChat", "", "chat", "(Lcom/smartai/assistant/data/local/entity/ChatEntity;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "markAsSynced", "ids", "(Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "observeBySession", "sessionId", "app_debug"})
@androidx.room.Dao()
public abstract interface ChatDao {
    
    /**
     * Menyisipkan satu pesan baru ke tabel `chats`.
     *
     * [OnConflictStrategy.REPLACE] menangani edge case di mana id duplikat
     * terjadi (meski jarang karena autoGenerate) — baris lama akan digantikan.
     *
     * @param chat Entitas pesan yang akan disimpan.
     * @return Row ID (`ROWID`) SQLite dari baris yang baru disisipkan.
     *  Berguna untuk mengonfirmasi sukses atau mendapatkan id pesan.
     */
    @androidx.room.Insert(onConflict = 1)
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object insertChat(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.local.entity.ChatEntity chat, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Long> $completion);
    
    /**
     * Mengambil **semua** pesan dari seluruh sesi, terurut dari terbaru ke terlama.
     *
     * Mengembalikan [Flow] sehingga setiap perubahan pada tabel `chats`
     * (INSERT/DELETE) langsung dipancarkan ke observer tanpa perlu query ulang.
     * Cocok untuk diobservasi di HistoryActivity via `collectLatest`.
     *
     * @return [Flow]<[List]<[ChatEntity]>> terurut `timestamp DESC`.
     */
    @androidx.room.Query(value = "SELECT * FROM chats ORDER BY timestamp DESC")
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.Flow<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> getAllChats();
    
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
    @androidx.room.Query(value = "SELECT * FROM chats ORDER BY timestamp DESC")
    @org.jetbrains.annotations.NotNull()
    public abstract java.util.List<com.smartai.assistant.data.local.entity.ChatEntity> getAllChatsSync();
    
    /**
     * Mengambil semua pesan dalam satu sesi percakapan tertentu.
     *
     * Pesan diurutkan `timestamp ASC` (terlama ke terbaru) agar urutan tampil
     * di ChatActivity sesuai urutan kronologis percakapan.
     *
     * @param id Nilai `session_id` yang akan difilter (parameter `:id` di SQL).
     * @return [List]<[ChatEntity]> milik sesi [id], terurut kronologis.
     */
    @androidx.room.Query(value = "SELECT * FROM chats WHERE session_id = :id ORDER BY timestamp ASC")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getBySession(@org.jetbrains.annotations.NotNull()
    java.lang.String id, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> $completion);
    
    /**
     * Mengambil pesan yang **belum tersinkron** ke server (`is_synced = 0`).
     *
     * Dipanggil [com.smartai.assistant.service.ChatSyncService] lewat
     * [com.smartai.assistant.data.repository.ChatRepository.syncPendingMessages].
     * Urutan `timestamp ASC` menjaga server menerima pesan sesuai urutan percakapan.
     *
     * @return daftar pesan yang menunggu dikirim; kosong bila semua sudah tersinkron.
     */
    @androidx.room.Query(value = "SELECT * FROM chats WHERE is_synced = 0 ORDER BY timestamp ASC")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getUnsyncedChats(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> $completion);
    
    /**
     * Menandai pesan sebagai sudah terkirim ke server.
     *
     * Dijalankan **setelah** server membalas sukses, bukan sebelumnya — kalau prosesnya
     * dibalik, pesan yang gagal terkirim akan dianggap tersinkron dan hilang selamanya.
     *
     * @param ids Primary key pesan yang berhasil dikirim.
     */
    @androidx.room.Query(value = "UPDATE chats SET is_synced = 1 WHERE id IN (:ids)")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object markAsSynced(@org.jetbrains.annotations.NotNull()
    java.util.List<java.lang.Long> ids, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    /**
     * Menghapus **semua** baris dari tabel `chats` secara permanen.
     *
     * Dipanggil dari [ChatRepository.clearHistory] ketika user mengkonfirmasi
     * "Hapus Semua" di HistoryActivity. Operasi ini tidak dapat dibatalkan.
     */
    @androidx.room.Query(value = "DELETE FROM chats")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object deleteAll(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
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
    @androidx.room.Query(value = "SELECT * FROM chats WHERE session_id = :sessionId ORDER BY timestamp ASC")
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.Flow<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> observeBySession(@org.jetbrains.annotations.NotNull()
    java.lang.String sessionId);
}