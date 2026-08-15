package com.smartai.assistant.di

import android.content.Context
import com.smartai.assistant.data.local.AppDatabase
import com.smartai.assistant.data.local.DatabaseHelper
import com.smartai.assistant.data.remote.AiService
import com.smartai.assistant.data.remote.RetrofitInstance
import com.smartai.assistant.data.repository.ChatRepository
import com.smartai.assistant.data.repository.ItemRemoteRepository
import com.smartai.assistant.data.repository.ItemRepository
import com.smartai.assistant.ui.chat.ChatViewModel
import com.smartai.assistant.ui.demo.ListViewModelFactory
import com.smartai.assistant.ui.history.HistoryViewModel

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

    /** Application context — aman disimpan selama proses hidup (bukan Activity context). */
    private val appContext = context.applicationContext

    /** Singleton Room database — thread-safe via double-checked locking. */
    private val database = AppDatabase.getInstance(appContext)

    /**
     * DAO mentah tabel `chats`.
     *
     * Diekspos (selain lewat [repository]) karena demo background task klasik
     * — [com.smartai.assistant.task.LoadHistoryAsyncTask] — memerlukan query
     * **sinkron/blocking** ([ChatDao.getAllChatsSync]), sementara [ChatRepository]
     * sengaja hanya menyediakan API `suspend`/[kotlinx.coroutines.flow.Flow].
     */
    val chatDao = database.chatDao()

    /** Layanan AI rule-based (offline). */
    val aiService = AiService()

    /**
     * Repository percakapan: Room + gerbang koneksi ([ChatRepository.requestAiResponse]).
     * [appContext] dibutuhkan untuk [com.smartai.assistant.utils.NetworkUtils].
     */
    val repository = ChatRepository(chatDao, appContext, aiService, RetrofitInstance.chatSyncApi)

    /** Repository CRUD SQLite native (ui.demo) — lihat [ItemRepository] & [DatabaseHelper]. */
    val itemRepository = ItemRepository(DatabaseHelper(appContext))

    /** Repository CRUD REST API (Retrofit, ui.demo) — lihat [ItemRemoteRepository] & [RetrofitInstance]. */
    val itemRemoteRepository = ItemRemoteRepository(RetrofitInstance.api)

    /**
     * Membuat [ChatViewModel.Factory] untuk sesi percakapan tertentu.
     *
     * Factory baru dibuat per sesi karena [sessionId] unik untuk setiap percakapan.
     * [repository] adalah singleton yang di-share (sudah memegang [aiService] di dalamnya).
     *
     * @param sessionId ID sesi percakapan yang aktif (dari Intent extra).
     */
    fun chatViewModelFactory(sessionId: String): ChatViewModel.Factory =
        ChatViewModel.Factory(repository, sessionId)

    /** Factory untuk [com.smartai.assistant.ui.demo.ListViewModel], dipakai oleh ListActivity. */
    fun listViewModelFactory(): ListViewModelFactory =
        ListViewModelFactory(itemRemoteRepository, itemRepository)

    /** Factory untuk [HistoryViewModel], dipakai tab Riwayat ([com.smartai.assistant.ui.main.HistoryFragment]). */
    fun historyViewModelFactory(): HistoryViewModel.Factory =
        HistoryViewModel.Factory(repository)
}
