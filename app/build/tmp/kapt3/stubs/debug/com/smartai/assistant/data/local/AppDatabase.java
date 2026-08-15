package com.smartai.assistant.data.local;

/**
 * Database Room utama aplikasi SmartAI Assistant.
 *
 * Kelas ini adalah **entry point** ke database lokal. Room men-generate
 * implementasi konkret dari class abstract ini pada compile time.
 *
 * ## Cara Mendapatkan Instance
 * Selalu gunakan [getInstance] — jangan panggil constructor secara langsung.
 * ```kotlin
 * val db = AppDatabase.getInstance(applicationContext)
 * val dao = db.chatDao()
 * ```
 *
 * ## Versioning & Migration
 * Setiap perubahan skema (tambah kolom, ubah tipe, hapus tabel) harus:
 * 1. Menaikkan nilai [version].
 * 2. Menyediakan objek [androidx.room.migration.Migration] dari versi lama ke baru.
 * 3. Mendaftarkan migration di [buildDatabase] via `.addMigrations(...)`.
 *
 * Contoh migration versi 1 → 2:
 * ```kotlin
 * val MIGRATION_1_2 = object : Migration(1, 2) {
 *    override fun migrate(db: SupportSQLiteDatabase) {
 *        db.execSQL("ALTER TABLE chats ADD COLUMN is_pinned INTEGER NOT NULL DEFAULT 0")
 *    }
 * }
 * ```
 *
 * @see ChatDao
 * @see ChatEntity
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\'\u0018\u0000 \u00052\u00020\u0001:\u0001\u0005B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&\u00a8\u0006\u0006"}, d2 = {"Lcom/smartai/assistant/data/local/AppDatabase;", "Landroidx/room/RoomDatabase;", "()V", "chatDao", "Lcom/smartai/assistant/data/local/dao/ChatDao;", "Companion", "app_debug"})
@androidx.room.Database(entities = {com.smartai.assistant.data.local.entity.ChatEntity.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends androidx.room.RoomDatabase {
    
    /**
     * Nama file SQLite yang disimpan di internal storage perangkat.
     *
     * Publik karena [com.smartai.assistant.job.BackupJobService] membutuhkannya
     * untuk menemukan file database lewat `context.getDatabasePath(DATABASE_NAME)`.
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String DATABASE_NAME = "smartai_db";
    
    /**
     * Migrasi 1 → 2: menambah kolom `is_synced` pada tabel `chats`.
     *
     * `ALTER TABLE ... ADD COLUMN` dipilih (bukan membuat ulang tabel) supaya
     * **riwayat chat pengguna tidak hilang**. `DEFAULT 0` membuat semua pesan lama
     * dianggap belum tersinkron, sehingga ikut terkirim pada sinkronisasi berikutnya.
     *
     * Tanpa Migration ini, [fallbackToDestructiveMigration] akan menghapus seluruh
     * database begitu versinya naik.
     */
    @org.jetbrains.annotations.NotNull()
    private static final androidx.room.migration.Migration MIGRATION_1_2 = null;
    
    /**
     * Instance tunggal yang di-share di seluruh aplikasi.
     *
     * [@Volatile] memastikan nilai terbaru selalu dibaca dari main memory,
     * bukan dari CPU cache thread tertentu — krusial untuk correctness
     * pada multi-threaded environment.
     */
    @kotlin.jvm.Volatile()
    @org.jetbrains.annotations.Nullable()
    private static volatile com.smartai.assistant.data.local.AppDatabase INSTANCE;
    @org.jetbrains.annotations.NotNull()
    public static final com.smartai.assistant.data.local.AppDatabase.Companion Companion = null;
    
    public AppDatabase() {
        super();
    }
    
    /**
     * Menyediakan akses ke [ChatDao] untuk operasi CRUD tabel `chats`.
     * Room men-generate implementasinya secara otomatis.
     */
    @org.jetbrains.annotations.NotNull()
    public abstract com.smartai.assistant.data.local.dao.ChatDao chatDao();
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\t\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u000bH\u0002J\u000e\u0010\f\u001a\u00020\u00062\u0006\u0010\n\u001a\u00020\u000bR\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\r"}, d2 = {"Lcom/smartai/assistant/data/local/AppDatabase$Companion;", "", "()V", "DATABASE_NAME", "", "INSTANCE", "Lcom/smartai/assistant/data/local/AppDatabase;", "MIGRATION_1_2", "Landroidx/room/migration/Migration;", "buildDatabase", "context", "Landroid/content/Context;", "getInstance", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        /**
         * Mengembalikan singleton [AppDatabase], membuat instance baru jika belum ada.
         *
         * Menggunakan pola **double-checked locking** untuk performa dan keamanan thread:
         * - Pengecekan pertama (tanpa lock) menghindari overhead `synchronized` pada
         *  kasus umum di mana instance sudah ada.
         * - Pengecekan kedua (dalam lock) memastikan hanya satu thread yang membangun
         *  database saat inisialisasi pertama kali.
         *
         * @param context Context aplikasi. Gunakan [Context.getApplicationContext] untuk
         *  menghindari memory leak — Activity/Fragment context tidak boleh disimpan
         *  dalam singleton.
         * @return Instance singleton [AppDatabase] yang siap digunakan.
         */
        @org.jetbrains.annotations.NotNull()
        public final com.smartai.assistant.data.local.AppDatabase getInstance(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return null;
        }
        
        /**
         * Membangun instance Room database baru.
         *
         * Dipanggil tepat satu kali selama siklus hidup aplikasi.
         *
         * **[fallbackToDestructiveMigration]** → jika versi skema tidak cocok dan tidak
         * ada Migration yang tersedia, Room akan menghapus dan membuat ulang database.
         * Data pengguna akan hilang. Hanya aman saat development.
         * Ganti dengan `.addMigrations(MIGRATION_1_2, ...)` sebelum production release.
         */
        private final com.smartai.assistant.data.local.AppDatabase buildDatabase(android.content.Context context) {
            return null;
        }
    }
}