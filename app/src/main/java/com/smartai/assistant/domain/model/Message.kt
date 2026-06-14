package com.smartai.assistant.domain.model

import java.util.UUID

/**
 * Domain model untuk satu pesan dalam percakapan chat.
 *
 * Digunakan di layer UI dan ViewModel — bukan sebagai entitas Room.
 * Konversi dari/ke [com.smartai.assistant.data.local.entity.ChatEntity]
 * dilakukan di [com.smartai.assistant.ui.chat.ChatViewModel].
 *
 * @property id ID unik pesan (UUID string). Digunakan [ChatAdapter] sebagai
 *   stable ID pada [DiffUtil.ItemCallback.areItemsTheSame].
 * @property text Isi teks pesan yang ditampilkan di bubble chat.
 * @property isFromUser `true` = bubble kanan (pengguna); `false` = bubble kiri (AI).
 * @property timestamp Unix epoch milliseconds; ditampilkan sebagai "HH:mm".
 */
data class Message(
    val id:         String  = UUID.randomUUID().toString(),
    val text:       String,
    val isFromUser: Boolean,
    val timestamp:  Long    = System.currentTimeMillis()
)
