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
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u000e\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012R\u0011\u0010\u0005\u001a\u00020\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0011\u0010\u000b\u001a\u00020\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e\u00a8\u0006\u0013"}, d2 = {"Lcom/smartai/assistant/di/AppContainer;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "aiService", "Lcom/smartai/assistant/data/remote/AiService;", "getAiService", "()Lcom/smartai/assistant/data/remote/AiService;", "database", "Lcom/smartai/assistant/data/local/AppDatabase;", "repository", "Lcom/smartai/assistant/data/repository/ChatRepository;", "getRepository", "()Lcom/smartai/assistant/data/repository/ChatRepository;", "chatViewModelFactory", "Lcom/smartai/assistant/ui/chat/ChatViewModel$Factory;", "sessionId", "", "app_debug"})
public final class AppContainer {
    
    /**
     * Singleton Room database — thread-safe via double-checked locking.
     */
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.local.AppDatabase database = null;
    
    /**
     * Repository untuk operasi baca/tulis pesan ke Room.
     */
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.repository.ChatRepository repository = null;
    
    /**
     * Layanan AI rule-based (offline).
     */
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.remote.AiService aiService = null;
    
    public AppContainer(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    /**
     * Repository untuk operasi baca/tulis pesan ke Room.
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.data.repository.ChatRepository getRepository() {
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
     * Membuat [ChatViewModel.Factory] untuk sesi percakapan tertentu.
     *
     * Factory baru dibuat per sesi karena [sessionId] unik untuk setiap percakapan.
     * [repository] dan [aiService] adalah singleton yang di-share.
     *
     * @param sessionId ID sesi percakapan yang aktif (dari Intent extra).
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.ui.chat.ChatViewModel.Factory chatViewModelFactory(@org.jetbrains.annotations.NotNull()
    java.lang.String sessionId) {
        return null;
    }
}