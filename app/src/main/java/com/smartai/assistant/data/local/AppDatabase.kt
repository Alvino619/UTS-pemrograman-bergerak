package com.smartai.assistant.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.smartai.assistant.data.local.dao.ChatDao
import com.smartai.assistant.data.local.entity.ChatEntity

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
 *     override fun migrate(db: SupportSQLiteDatabase) {
 *         db.execSQL("ALTER TABLE chats ADD COLUMN is_pinned INTEGER NOT NULL DEFAULT 0")
 *     }
 * }
 * ```
 *
 * @see ChatDao
 * @see ChatEntity
 */
@Database(
    entities  = [ChatEntity::class],
    version   = 1,
    exportSchema = false          // set true + tentukan schemaLocation untuk production
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Menyediakan akses ke [ChatDao] untuk operasi CRUD tabel `chats`.
     * Room men-generate implementasinya secara otomatis.
     */
    abstract fun chatDao(): ChatDao

    // ══════════════════════════════════════════════════════════════════════
    // Singleton — hanya satu instance AppDatabase per proses aplikasi
    // ══════════════════════════════════════════════════════════════════════
    companion object {

        /** Nama file SQLite yang disimpan di internal storage perangkat. */
        private const val DATABASE_NAME = "smartai_db"

        /**
         * Instance tunggal yang di-share di seluruh aplikasi.
         *
         * [@Volatile] memastikan nilai terbaru selalu dibaca dari main memory,
         * bukan dari CPU cache thread tertentu — krusial untuk correctness
         * pada multi-threaded environment.
         */
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Mengembalikan singleton [AppDatabase], membuat instance baru jika belum ada.
         *
         * Menggunakan pola **double-checked locking** untuk performa dan keamanan thread:
         * - Pengecekan pertama (tanpa lock) menghindari overhead `synchronized` pada
         *   kasus umum di mana instance sudah ada.
         * - Pengecekan kedua (dalam lock) memastikan hanya satu thread yang membangun
         *   database saat inisialisasi pertama kali.
         *
         * @param context Context aplikasi. Gunakan [Context.getApplicationContext] untuk
         *   menghindari memory leak — Activity/Fragment context tidak boleh disimpan
         *   dalam singleton.
         * @return Instance singleton [AppDatabase] yang siap digunakan.
         */
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                // Cek ulang setelah masuk synchronized block —
                // thread lain mungkin sudah membuat instance saat kita menunggu lock
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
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
        private fun buildDatabase(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,     // application context (bukan Activity)
                AppDatabase::class.java,
                DATABASE_NAME
            )
                // TODO: Ganti dengan .addMigrations(...) sebelum rilis ke production
                .fallbackToDestructiveMigration()
                .build()
    }
}
