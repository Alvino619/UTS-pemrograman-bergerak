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
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0005\bg\u0018\u00002\u00020\u0001J\u000e\u0010\u0002\u001a\u00020\u0003H\u00a7@\u00a2\u0006\u0002\u0010\u0004J\u0014\u0010\u0005\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u00070\u0006H\'J\u001c\u0010\t\u001a\b\u0012\u0004\u0012\u00020\b0\u00072\u0006\u0010\n\u001a\u00020\u000bH\u00a7@\u00a2\u0006\u0002\u0010\fJ\u0016\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\bH\u00a7@\u00a2\u0006\u0002\u0010\u0010J\u001c\u0010\u0011\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u00070\u00062\u0006\u0010\u0012\u001a\u00020\u000bH\'\u00a8\u0006\u0013"}, d2 = {"Lcom/smartai/assistant/data/local/dao/ChatDao;", "", "deleteAll", "", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllChats", "Lkotlinx/coroutines/flow/Flow;", "", "Lcom/smartai/assistant/data/local/entity/ChatEntity;", "getBySession", "id", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "insertChat", "", "chat", "(Lcom/smartai/assistant/data/local/entity/ChatEntity;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "observeBySession", "sessionId", "app_debug"})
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