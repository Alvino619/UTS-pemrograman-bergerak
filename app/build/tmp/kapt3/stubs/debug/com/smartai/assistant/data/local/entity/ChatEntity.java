package com.smartai.assistant.data.local.entity;

/**
 * Entitas Room yang merepresentasikan **satu pesan** dalam percakapan.
 *
 * Room menggunakan kelas ini untuk mendefinisikan skema tabel `chats` secara
 * otomatis. Setiap properti yang tidak di-annotasi [@Ignore] menjadi kolom
 * dalam tabel SQLite.
 *
 * ## Struktur tabel `chats`
 * | Kolom       | Tipe    | Keterangan                                    |
 * |-------------|---------|-----------------------------------------------|
 * | id          | INTEGER | Primary key, auto-increment                   |
 * | message     | TEXT    | Isi teks pesan                                |
 * | is_user     | INTEGER | 1 = dari pengguna, 0 = dari AI (SQLite bool)  |
 * | timestamp   | INTEGER | Unix epoch milliseconds                       |
 * | session_id  | TEXT    | ID sesi percakapan untuk pengelompokan        |
 * | is_synced   | INTEGER | 1 = sudah dikirim ke server, 0 = belum        |
 *
 * @property id Primary key yang di-generate otomatis oleh Room.
 *  Nilai default `0` menandakan pesan belum disimpan ke database.
 * @property message Teks isi pesan — tidak boleh kosong.
 * @property isUser `true` jika pesan berasal dari pengguna,
 *  `false` jika respons dari AI.
 * @property timestamp Waktu pesan dibuat dalam Unix epoch milliseconds.
 *  Default ke waktu saat objek dibuat.
 * @property sessionId ID unik sesi percakapan. Digunakan untuk
 *  mengelompokkan dan memfilter pesan per sesi ([ChatDao.getBySession]).
 * @property isSynced `false` selama pesan belum berhasil dikirim ke server.
 *  [com.smartai.assistant.service.ChatSyncService] hanya mengirim baris dengan
 *  nilai `false` ([ChatDao.getUnsyncedChats]), lalu menandainya `true`
 *  ([ChatDao.markAsSynced]) supaya pesan yang sama tidak terkirim dua kali.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0015\n\u0002\u0010\b\n\u0002\b\u0002\b\u0087\b\u0018\u00002\u00020\u0001B;\u0012\b\b\u0002\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\u0003\u0012\u0006\u0010\t\u001a\u00020\u0005\u0012\b\b\u0002\u0010\n\u001a\u00020\u0007\u00a2\u0006\u0002\u0010\u000bJ\t\u0010\u0013\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0014\u001a\u00020\u0005H\u00c6\u0003J\t\u0010\u0015\u001a\u00020\u0007H\u00c6\u0003J\t\u0010\u0016\u001a\u00020\u0003H\u00c6\u0003J\t\u0010\u0017\u001a\u00020\u0005H\u00c6\u0003J\t\u0010\u0018\u001a\u00020\u0007H\u00c6\u0003JE\u0010\u0019\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\u00032\b\b\u0002\u0010\t\u001a\u00020\u00052\b\b\u0002\u0010\n\u001a\u00020\u0007H\u00c6\u0001J\u0013\u0010\u001a\u001a\u00020\u00072\b\u0010\u001b\u001a\u0004\u0018\u00010\u0001H\u00d6\u0003J\t\u0010\u001c\u001a\u00020\u001dH\u00d6\u0001J\t\u0010\u001e\u001a\u00020\u0005H\u00d6\u0001R\u0016\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0016\u0010\n\u001a\u00020\u00078\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000eR\u0016\u0010\u0006\u001a\u00020\u00078\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u000eR\u0016\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0016\u0010\t\u001a\u00020\u00058\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0010R\u0016\u0010\b\u001a\u00020\u00038\u0006X\u0087\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\r\u00a8\u0006\u001f"}, d2 = {"Lcom/smartai/assistant/data/local/entity/ChatEntity;", "", "id", "", "message", "", "isUser", "", "timestamp", "sessionId", "isSynced", "(JLjava/lang/String;ZJLjava/lang/String;Z)V", "getId", "()J", "()Z", "getMessage", "()Ljava/lang/String;", "getSessionId", "getTimestamp", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "other", "hashCode", "", "toString", "app_debug"})
@androidx.room.Entity(tableName = "chats")
public final class ChatEntity {
    @androidx.room.PrimaryKey(autoGenerate = true)
    @androidx.room.ColumnInfo(name = "id")
    private final long id = 0L;
    @androidx.room.ColumnInfo(name = "message")
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String message = null;
    @androidx.room.ColumnInfo(name = "is_user")
    private final boolean isUser = false;
    @androidx.room.ColumnInfo(name = "timestamp")
    private final long timestamp = 0L;
    @androidx.room.ColumnInfo(name = "session_id")
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String sessionId = null;
    @androidx.room.ColumnInfo(name = "is_synced")
    private final boolean isSynced = false;
    
    public ChatEntity(long id, @org.jetbrains.annotations.NotNull()
    java.lang.String message, boolean isUser, long timestamp, @org.jetbrains.annotations.NotNull()
    java.lang.String sessionId, boolean isSynced) {
        super();
    }
    
    public final long getId() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getMessage() {
        return null;
    }
    
    public final boolean isUser() {
        return false;
    }
    
    public final long getTimestamp() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getSessionId() {
        return null;
    }
    
    public final boolean isSynced() {
        return false;
    }
    
    public final long component1() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component2() {
        return null;
    }
    
    public final boolean component3() {
        return false;
    }
    
    public final long component4() {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component5() {
        return null;
    }
    
    public final boolean component6() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.data.local.entity.ChatEntity copy(long id, @org.jetbrains.annotations.NotNull()
    java.lang.String message, boolean isUser, long timestamp, @org.jetbrains.annotations.NotNull()
    java.lang.String sessionId, boolean isSynced) {
        return null;
    }
    
    @java.lang.Override()
    public boolean equals(@org.jetbrains.annotations.Nullable()
    java.lang.Object other) {
        return false;
    }
    
    @java.lang.Override()
    public int hashCode() {
        return 0;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public java.lang.String toString() {
        return null;
    }
}