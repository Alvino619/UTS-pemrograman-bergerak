package com.smartai.assistant.di

import android.content.Context
import com.smartai.assistant.data.local.AppDatabase
import com.smartai.assistant.data.remote.AiService
import com.smartai.assistant.data.repository.ChatRepository
import com.smartai.assistant.ui.chat.ChatViewModel

/**
 * Manual Dependency Injection container untuk seluruh aplikasi.
 *
 * Di-instantiate sekali di [com.smartai.assistant.SmartAiApplication] menggunakan
 * `by lazy`, sehingga semua dependencies dibuat pada saat pertama diakses dan
 * bertahan selama proses aplikasi hidup.
 *
 * ## Cara mengakses dari Activity
 * ```kotlin
 * val container = (application as SmartAiApplication).container
 * val factory   = container.chatViewModelFactory(sessionId)
 * val viewModel = ViewModelProvider(this, factory)[ChatViewModel::class.java]
 * ```
 *
 * @param context Application context (tidak menyimpan Activity context).
 */
class AppContainer(context: Context) {

    /** Singleton Room database — thread-safe via double-checked locking. */
    private val database = AppDatabase.getInstance(context)

    /** Repository untuk operasi baca/tulis pesan ke Room. */
    val repository = ChatRepository(database.chatDao())

    /** Layanan AI rule-based (offline). */
    val aiService = AiService()

    /**
     * Membuat [ChatViewModel.Factory] untuk sesi percakapan tertentu.
     *
     * Factory baru dibuat per sesi karena [sessionId] unik untuk setiap percakapan.
     * [repository] dan [aiService] adalah singleton yang di-share.
     *
     * @param sessionId ID sesi percakapan yang aktif (dari Intent extra).
     */
    fun chatViewModelFactory(sessionId: String): ChatViewModel.Factory =
        ChatViewModel.Factory(repository, aiService, sessionId)
}
