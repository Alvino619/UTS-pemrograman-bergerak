package com.smartai.assistant.di;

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
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000X\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u000e\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 J\u0006\u0010!\u001a\u00020\"J\u0006\u0010#\u001a\u00020$R\u0011\u0010\u0005\u001a\u00020\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0016\u0010\t\u001a\n \n*\u0004\u0018\u00010\u00030\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0011\u0010\u000b\u001a\u00020\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0011\u0010\u0011\u001a\u00020\u0012\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0015\u001a\u00020\u0016\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\u0019\u001a\u00020\u001a\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u001c\u00a8\u0006%"}, d2 = {"Lcom/smartai/assistant/di/AppContainer;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "aiService", "Lcom/smartai/assistant/data/remote/AiService;", "getAiService", "()Lcom/smartai/assistant/data/remote/AiService;", "appContext", "kotlin.jvm.PlatformType", "chatDao", "Lcom/smartai/assistant/data/local/dao/ChatDao;", "getChatDao", "()Lcom/smartai/assistant/data/local/dao/ChatDao;", "database", "Lcom/smartai/assistant/data/local/AppDatabase;", "itemRemoteRepository", "Lcom/smartai/assistant/data/repository/ItemRemoteRepository;", "getItemRemoteRepository", "()Lcom/smartai/assistant/data/repository/ItemRemoteRepository;", "itemRepository", "Lcom/smartai/assistant/data/repository/ItemRepository;", "getItemRepository", "()Lcom/smartai/assistant/data/repository/ItemRepository;", "repository", "Lcom/smartai/assistant/data/repository/ChatRepository;", "getRepository", "()Lcom/smartai/assistant/data/repository/ChatRepository;", "chatViewModelFactory", "Lcom/smartai/assistant/ui/chat/ChatViewModel$Factory;", "sessionId", "", "historyViewModelFactory", "Lcom/smartai/assistant/ui/history/HistoryViewModel$Factory;", "listViewModelFactory", "Lcom/smartai/assistant/ui/demo/ListViewModelFactory;", "app_debug"})
public final class AppContainer {
    
    /**
     * Application context — aman disimpan selama proses hidup (bukan Activity context).
     */
    private final android.content.Context appContext = null;
    
    /**
     * Singleton Room database — thread-safe via double-checked locking.
     */
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.local.AppDatabase database = null;
    
    /**
     * DAO mentah tabel `chats`.
     *
     * Diekspos (selain lewat [repository]) karena demo background task klasik
     * — [com.smartai.assistant.task.LoadHistoryAsyncTask] — memerlukan query
     * **sinkron/blocking** ([ChatDao.getAllChatsSync]), sementara [ChatRepository]
     * sengaja hanya menyediakan API `suspend`/[kotlinx.coroutines.flow.Flow].
     */
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.local.dao.ChatDao chatDao = null;
    
    /**
     * Layanan AI rule-based (offline).
     */
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.remote.AiService aiService = null;
    
    /**
     * Repository percakapan: Room + gerbang koneksi ([ChatRepository.requestAiResponse]).
     * [appContext] dibutuhkan untuk [com.smartai.assistant.utils.NetworkUtils].
     */
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.repository.ChatRepository repository = null;
    
    /**
     * Repository CRUD SQLite native (ui.demo) — lihat [ItemRepository] & [DatabaseHelper].
     */
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.repository.ItemRepository itemRepository = null;
    
    /**
     * Repository CRUD REST API (Retrofit, ui.demo) — lihat [ItemRemoteRepository] & [RetrofitInstance].
     */
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.repository.ItemRemoteRepository itemRemoteRepository = null;
    
    public AppContainer(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    /**
     * DAO mentah tabel `chats`.
     *
     * Diekspos (selain lewat [repository]) karena demo background task klasik
     * — [com.smartai.assistant.task.LoadHistoryAsyncTask] — memerlukan query
     * **sinkron/blocking** ([ChatDao.getAllChatsSync]), sementara [ChatRepository]
     * sengaja hanya menyediakan API `suspend`/[kotlinx.coroutines.flow.Flow].
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.data.local.dao.ChatDao getChatDao() {
        return null;
    }
    
    /**
     * Layanan AI rule-based (offline).
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.data.remote.AiService getAiService() {
        return null;
    }
    
    /**
     * Repository percakapan: Room + gerbang koneksi ([ChatRepository.requestAiResponse]).
     * [appContext] dibutuhkan untuk [com.smartai.assistant.utils.NetworkUtils].
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.data.repository.ChatRepository getRepository() {
        return null;
    }
    
    /**
     * Repository CRUD SQLite native (ui.demo) — lihat [ItemRepository] & [DatabaseHelper].
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.data.repository.ItemRepository getItemRepository() {
        return null;
    }
    
    /**
     * Repository CRUD REST API (Retrofit, ui.demo) — lihat [ItemRemoteRepository] & [RetrofitInstance].
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.data.repository.ItemRemoteRepository getItemRemoteRepository() {
        return null;
    }
    
    /**
     * Membuat [ChatViewModel.Factory] untuk sesi percakapan tertentu.
     *
     * Factory baru dibuat per sesi karena [sessionId] unik untuk setiap percakapan.
     * [repository] adalah singleton yang di-share (sudah memegang [aiService] di dalamnya).
     *
     * @param sessionId ID sesi percakapan yang aktif (dari Intent extra).
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.ui.chat.ChatViewModel.Factory chatViewModelFactory(@org.jetbrains.annotations.NotNull()
    java.lang.String sessionId) {
        return null;
    }
    
    /**
     * Factory untuk [com.smartai.assistant.ui.demo.ListViewModel], dipakai oleh ListActivity.
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.ui.demo.ListViewModelFactory listViewModelFactory() {
        return null;
    }
    
    /**
     * Factory untuk [HistoryViewModel], dipakai tab Riwayat ([com.smartai.assistant.ui.main.HistoryFragment]).
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.ui.history.HistoryViewModel.Factory historyViewModelFactory() {
        return null;
    }
}