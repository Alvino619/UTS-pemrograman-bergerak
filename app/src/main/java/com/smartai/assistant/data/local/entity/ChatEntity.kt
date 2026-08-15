package com.smartai.assistant.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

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
 *   Nilai default `0` menandakan pesan belum disimpan ke database.
 * @property message Teks isi pesan — tidak boleh kosong.
 * @property isUser `true` jika pesan berasal dari pengguna,
 *   `false` jika respons dari AI.
 * @property timestamp Waktu pesan dibuat dalam Unix epoch milliseconds.
 *   Default ke waktu saat objek dibuat.
 * @property sessionId ID unik sesi percakapan. Digunakan untuk
 *   mengelompokkan dan memfilter pesan per sesi ([ChatDao.getBySession]).
 * @property isSynced `false` selama pesan belum berhasil dikirim ke server.
 *   [com.smartai.assistant.service.ChatSyncService] hanya mengirim baris dengan
 *   nilai `false` ([ChatDao.getUnsyncedChats]), lalu menandainya `true`
 *   ([ChatDao.markAsSynced]) supaya pesan yang sama tidak terkirim dua kali.
 */
@Entity(tableName = "chats")
data class ChatEntity(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "message")
    val message: String,

    @ColumnInfo(name = "is_user")
    val isUser: Boolean,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "session_id")
    val sessionId: String,

    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean = false
)
