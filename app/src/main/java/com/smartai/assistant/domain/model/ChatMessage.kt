package com.smartai.assistant.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// TODO: Define domain model for chat messages
@Parcelize
data class ChatMessage(
    val id: Long = 0,
    val message: String = "",
    val isFromUser: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
) : Parcelable
