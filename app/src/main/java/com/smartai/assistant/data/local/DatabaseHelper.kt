package com.smartai.assistant.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteOpenHelper
import com.smartai.assistant.ui.demo.DemoItem
import timber.log.Timber

/**
 * SQLite native (bukan Room) untuk tabel `item` — materi SQLiteOpenHelper murni:
 * CREATE TABLE manual, ContentValues untuk insert/update, dan Cursor untuk membaca baris.
 *
 * Operasi di kelas ini **sinkron/blocking** (API [SQLiteDatabase] memang begitu) —
 * jangan panggil langsung dari main thread. Gunakan
 * [com.smartai.assistant.data.repository.ItemRepository], yang membungkus setiap
 * pemanggilan dengan `withContext(Dispatchers.IO)`.
 */
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME    = "smartaiassistant.db"
        const val DATABASE_VERSION = 1

        const val TABLE_ITEM        = "item"
        const val COLUMN_ID         = "id"
        const val COLUMN_NAMA       = "nama"
        const val COLUMN_DESKRIPSI  = "deskripsi"
        const val COLUMN_TANGGAL    = "tanggal"

        private val SEED_ITEMS = listOf(
            Triple("Activity & Intent", "Berpindah layar dan mengirim data lewat Explicit Intent + Bundle.", "2026-07-20"),
            Triple("Intent Filter & Deep Link", "Membuka DetailActivity dari luar aplikasi lewat custom scheme smartai://detail/{id}.", "2026-07-22"),
            Triple("Fragment & Bundle", "Menyisipkan DetailFragment ke DetailActivity lewat arguments Bundle.", "2026-07-24")
        )
    }

    // CREATE TABLE — dijalankan sekali saat file database belum pernah ada.
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_ITEM (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAMA TEXT NOT NULL,
                $COLUMN_DESKRIPSI TEXT,
                $COLUMN_TANGGAL TEXT
            )
            """.trimIndent()
        )

        // Seed data awal supaya list & demo deep link tidak kosong saat pertama kali dijalankan.
        SEED_ITEMS.forEach { (nama, deskripsi, tanggal) ->
            val values = ContentValues().apply {
                put(COLUMN_NAMA, nama)
                put(COLUMN_DESKRIPSI, deskripsi)
                put(COLUMN_TANGGAL, tanggal)
            }
            db.insert(TABLE_ITEM, null, values)
        }
    }

    // Migrasi skema: cara paling sederhana — DROP lalu buat ulang (data lama hilang).
    // Untuk app produksi, ganti dengan ALTER TABLE per step version agar data tidak hilang.
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ITEM")
        onCreate(db)
    }

    // ════════════════════════════════════════════════════════════════════════
    // CREATE — INSERT lewat ContentValues
    // ════════════════════════════════════════════════════════════════════════
    fun insertItem(item: DemoItem): Long {
        val values = ContentValues().apply {
            put(COLUMN_NAMA, item.nama)
            put(COLUMN_DESKRIPSI, item.deskripsi)
            put(COLUMN_TANGGAL, item.tanggal)
        }
        return try {
            // insert() mengembalikan rowid baris baru, atau -1 jika gagal.
            writableDatabase.insert(TABLE_ITEM, null, values)
        } catch (e: SQLiteException) {
            Timber.e(e, "Gagal insert item")
            -1L
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // READ — SELECT * FROM item, iterasi via Cursor
    // ════════════════════════════════════════════════════════════════════════
    fun getAllItems(): List<DemoItem> {
        val items = mutableListOf<DemoItem>()
        try {
            readableDatabase.query(
                TABLE_ITEM,             // table
                null,                   // columns — null = semua kolom (SELECT *)
                null, null,             // selection, selectionArgs — null = tanpa WHERE
                null, null,             // groupBy, having
                "$COLUMN_ID DESC"       // orderBy — item terbaru di atas
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    items.add(cursor.toDemoItem())
                }
            }
        } catch (e: SQLiteException) {
            Timber.e(e, "Gagal membaca daftar item")
        }
        return items
    }

    // READ satu baris — SELECT * FROM item WHERE id = ?
    fun getItemById(id: Long): DemoItem? {
        return try {
            readableDatabase.query(
                TABLE_ITEM,
                null,
                "$COLUMN_ID = ?",
                arrayOf(id.toString()),
                null, null, null
            ).use { cursor ->
                if (cursor.moveToFirst()) cursor.toDemoItem() else null
            }
        } catch (e: SQLiteException) {
            Timber.e(e, "Gagal membaca item id=$id")
            null
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // UPDATE — UPDATE item SET ... WHERE id = ?
    // ════════════════════════════════════════════════════════════════════════
    fun updateItem(item: DemoItem): Int {
        val values = ContentValues().apply {
            put(COLUMN_NAMA, item.nama)
            put(COLUMN_DESKRIPSI, item.deskripsi)
            put(COLUMN_TANGGAL, item.tanggal)
        }
        return try {
            // update() mengembalikan jumlah baris yang berubah (0 jika id tidak ditemukan).
            writableDatabase.update(TABLE_ITEM, values, "$COLUMN_ID = ?", arrayOf(item.id.toString()))
        } catch (e: SQLiteException) {
            Timber.e(e, "Gagal update item id=${item.id}")
            0
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // DELETE — DELETE FROM item WHERE id = ?
    // ════════════════════════════════════════════════════════════════════════
    fun deleteItem(id: Long): Int {
        return try {
            writableDatabase.delete(TABLE_ITEM, "$COLUMN_ID = ?", arrayOf(id.toString()))
        } catch (e: SQLiteException) {
            Timber.e(e, "Gagal hapus item id=$id")
            0
        }
    }

    /** Memetakan baris Cursor pada posisi saat ini menjadi [DemoItem]. */
    private fun android.database.Cursor.toDemoItem() = DemoItem(
        id        = getLong(getColumnIndexOrThrow(COLUMN_ID)),
        nama      = getString(getColumnIndexOrThrow(COLUMN_NAMA)),
        deskripsi = getString(getColumnIndexOrThrow(COLUMN_DESKRIPSI)) ?: "",
        tanggal   = getString(getColumnIndexOrThrow(COLUMN_TANGGAL)) ?: ""
    )
}
