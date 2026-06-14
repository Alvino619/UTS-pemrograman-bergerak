package com.smartai.assistant.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// TODO: Add helper/utility functions
object Helper {
    fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
