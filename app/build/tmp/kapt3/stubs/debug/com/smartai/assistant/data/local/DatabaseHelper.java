package com.smartai.assistant.data.local;

/**
 * SQLite native (bukan Room) untuk tabel `item` — materi SQLiteOpenHelper murni:
 * CREATE TABLE manual, ContentValues untuk insert/update, dan Cursor untuk membaca baris.
 *
 * Operasi di kelas ini **sinkron/blocking** (API [SQLiteDatabase] memang begitu) —
 * jangan panggil langsung dari main thread. Gunakan
 * [com.smartai.assistant.data.repository.ItemRepository], yang membungkus setiap
 * pemanggilan dengan `withContext(Dispatchers.IO)`.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u0000 \u00192\u00020\u0001:\u0001\u0019B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u000e\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bJ\f\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nJ\u0010\u0010\f\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\u0007\u001a\u00020\bJ\u000e\u0010\r\u001a\u00020\b2\u0006\u0010\u000e\u001a\u00020\u000bJ\u0010\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J \u0010\u0013\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0014\u001a\u00020\u00062\u0006\u0010\u0015\u001a\u00020\u0006H\u0016J\u000e\u0010\u0016\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u000bJ\f\u0010\u0017\u001a\u00020\u000b*\u00020\u0018H\u0002\u00a8\u0006\u001a"}, d2 = {"Lcom/smartai/assistant/data/local/DatabaseHelper;", "Landroid/database/sqlite/SQLiteOpenHelper;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "deleteItem", "", "id", "", "getAllItems", "", "Lcom/smartai/assistant/ui/demo/DemoItem;", "getItemById", "insertItem", "item", "onCreate", "", "db", "Landroid/database/sqlite/SQLiteDatabase;", "onUpgrade", "oldVersion", "newVersion", "updateItem", "toDemoItem", "Landroid/database/Cursor;", "Companion", "app_debug"})
public final class DatabaseHelper extends android.database.sqlite.SQLiteOpenHelper {
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String DATABASE_NAME = "smartaiassistant.db";
    public static final int DATABASE_VERSION = 1;
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String TABLE_ITEM = "item";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String COLUMN_ID = "id";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String COLUMN_NAMA = "nama";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String COLUMN_DESKRIPSI = "deskripsi";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String COLUMN_TANGGAL = "tanggal";
    @org.jetbrains.annotations.NotNull()
    private static final java.util.List<kotlin.Triple<java.lang.String, java.lang.String, java.lang.String>> SEED_ITEMS = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.smartai.assistant.data.local.DatabaseHelper.Companion Companion = null;
    
    public DatabaseHelper(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super(null, null, null, 0);
    }
    
    @java.lang.Override()
    public void onCreate(@org.jetbrains.annotations.NotNull()
    android.database.sqlite.SQLiteDatabase db) {
    }
    
    @java.lang.Override()
    public void onUpgrade(@org.jetbrains.annotations.NotNull()
    android.database.sqlite.SQLiteDatabase db, int oldVersion, int newVersion) {
    }
    
    public final long insertItem(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.ui.demo.DemoItem item) {
        return 0L;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.smartai.assistant.ui.demo.DemoItem> getAllItems() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final com.smartai.assistant.ui.demo.DemoItem getItemById(long id) {
        return null;
    }
    
    public final int updateItem(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.ui.demo.DemoItem item) {
        return 0;
    }
    
    public final int deleteItem(long id) {
        return 0;
    }
    
    /**
     * Memetakan baris Cursor pada posisi saat ini menjadi [DemoItem].
     */
    private final com.smartai.assistant.ui.demo.DemoItem toDemoItem(android.database.Cursor $this$toDemoItem) {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\b\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0086T\u00a2\u0006\u0002\n\u0000R&\u0010\u000b\u001a\u001a\u0012\u0016\u0012\u0014\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u00040\r0\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000f"}, d2 = {"Lcom/smartai/assistant/data/local/DatabaseHelper$Companion;", "", "()V", "COLUMN_DESKRIPSI", "", "COLUMN_ID", "COLUMN_NAMA", "COLUMN_TANGGAL", "DATABASE_NAME", "DATABASE_VERSION", "", "SEED_ITEMS", "", "Lkotlin/Triple;", "TABLE_ITEM", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}