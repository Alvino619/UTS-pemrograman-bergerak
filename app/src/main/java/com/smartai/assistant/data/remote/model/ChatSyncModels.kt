package com.smartai.assistant.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * Body JSON yang dikirim ke server untuk **satu** pesan riwayat chat.
 *
 * Dipisahkan dari [com.smartai.assistant.data.local.entity.ChatEntity] (DTO ≠ entity):
 * `id` lokal dan kolom `is_synced` adalah urusan database, tidak perlu dikirim ke server.
 *
 * @property sessionId ID sesi percakapan asal pesan.
 * @property message Isi teks pesan.
 * @property isUser `true` bila pesan berasal dari pengguna.
 * @property timestamp Unix epoch milliseconds saat pesan dibuat.
 */
data class ChatSyncRequest(
    @SerializedName("session_id") val sessionId: String,
    @SerializedName("message")    val message:   String,
    @SerializedName("is_user")    val isUser:    Boolean,
    @SerializedName("timestamp")  val timestamp: Long
)

/**
 * Balasan server untuk satu pesan yang tersinkron.
 *
 * JSONPlaceholder (endpoint dummy, lihat [com.smartai.assistant.data.remote.RetrofitInstance])
 * membalas POST dengan `id` baris yang "dibuat" — cukup untuk memastikan request
 * benar-benar sampai dan diproses.
 *
 * @property id ID yang diberikan server.
 */
data class ChatSyncResponse(
    @SerializedName("id") val id: Int = 0
)
