package com.smartai.assistant.ui.demo

/**
 * Model data demo untuk materi Activity/Intent/Fragment/Bundle & RecyclerView/SQLite.
 *
 * @property id `0L` berarti item ini belum tersimpan ke database (baris baru).
 *   Setelah insert, SQLite mengisi id sebenarnya (autoincrement rowid).
 * @property tanggal Disimpan sebagai teks format `yyyy-MM-dd` agar bisa di-sort
 *   secara leksikografis langsung oleh SQL tanpa fungsi tanggal khusus.
 */
data class DemoItem(
    val id:        Long = 0L,
    val nama:      String,
    val deskripsi: String,
    val tanggal:   String
)
