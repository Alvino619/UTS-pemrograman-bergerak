package com.smartai.assistant.ui.chat;

/**
 * ViewModel untuk layar chat ([ChatActivity]).
 *
 * Bertanggung jawab atas:
 * - Mengamati pesan dalam sesi aktif dari Room via [ChatRepository.observeSessionMessages].
 * - Mengirim pesan pengguna ke Room dan memicu permintaan respons ke [AiService].
 * - Mengelola status typing indicator melalui [isTyping].
 *
 * Dibuat via [Factory] agar dapat menerima dependencies yang diinjeksikan.
 * ViewModel bertahan melalui konfigurasi ulang (rotasi layar).
 *
 * @param repository Akses data percakapan melalui Room.
 * @param aiService  Layanan AI (rule-based offline).
 * @param sessionId  ID sesi percakapan aktif, diterima dari Intent extra.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001:\u0001\u0019B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\u0002\u0010\bJ\b\u0010\u0015\u001a\u00020\u0016H\u0002J\u000e\u0010\u0017\u001a\u00020\u00162\u0006\u0010\u0018\u001a\u00020\u0007R\u001c\u0010\t\u001a\u0010\u0012\f\u0012\n \f*\u0004\u0018\u00010\u000b0\u000b0\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000f0\u000e0\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u000b0\u0011\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0012R\u001d\u0010\u0013\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000f0\u000e0\u0011\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0012R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001a"}, d2 = {"Lcom/smartai/assistant/ui/chat/ChatViewModel;", "Landroidx/lifecycle/ViewModel;", "repository", "Lcom/smartai/assistant/data/repository/ChatRepository;", "aiService", "Lcom/smartai/assistant/data/remote/AiService;", "sessionId", "", "(Lcom/smartai/assistant/data/repository/ChatRepository;Lcom/smartai/assistant/data/remote/AiService;Ljava/lang/String;)V", "_isTyping", "Landroidx/lifecycle/MutableLiveData;", "", "kotlin.jvm.PlatformType", "_messages", "", "Lcom/smartai/assistant/domain/model/Message;", "isTyping", "Landroidx/lifecycle/LiveData;", "()Landroidx/lifecycle/LiveData;", "messages", "getMessages", "observeMessages", "", "sendMessage", "text", "Factory", "app_debug"})
public final class ChatViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.repository.ChatRepository repository = null;
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.remote.AiService aiService = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String sessionId = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.MutableLiveData<java.util.List<com.smartai.assistant.domain.model.Message>> _messages = null;
    
    /**
     * Daftar pesan sesi aktif yang diperbarui otomatis saat data Room berubah.
     */
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.LiveData<java.util.List<com.smartai.assistant.domain.model.Message>> messages = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.MutableLiveData<java.lang.Boolean> _isTyping = null;
    
    /**
     * `true` saat AI sedang memproses respons; `false` saat selesai atau idle.
     */
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.LiveData<java.lang.Boolean> isTyping = null;
    
    public ChatViewModel(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.repository.ChatRepository repository, @org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.remote.AiService aiService, @org.jetbrains.annotations.NotNull()
    java.lang.String sessionId) {
        super();
    }
    
    /**
     * Daftar pesan sesi aktif yang diperbarui otomatis saat data Room berubah.
     */
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<java.util.List<com.smartai.assistant.domain.model.Message>> getMessages() {
        return null;
    }
    
    /**
     * `true` saat AI sedang memproses respons; `false` saat selesai atau idle.
     */
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<java.lang.Boolean> isTyping() {
        return null;
    }
    
    /**
     * Mengamati perubahan pesan dalam sesi ini secara reaktif.
     * Flow dari Room otomatis memancarkan nilai terbaru setiap ada perubahan DB.
     */
    private final void observeMessages() {
    }
    
    /**
     * Memproses pesan yang dikirim pengguna.
     *
     * Alur:
     * 1. Simpan pesan pengguna ke Room → Flow memperbarui UI otomatis.
     * 2. Tampilkan typing indicator.
     * 3. Minta respons ke [AiService] (suspend — ada delay 800ms simulasi).
     * 4. Simpan respons AI ke Room → Flow memperbarui UI otomatis.
     * 5. Sembunyikan typing indicator.
     *
     * @param text Teks yang diketik pengguna; diabaikan jika kosong setelah di-trim.
     */
    public final void sendMessage(@org.jetbrains.annotations.NotNull()
    java.lang.String text) {
    }
    
    /**
     * Factory untuk membuat [ChatViewModel] dengan injeksi manual.
     *
     * Diperlukan karena ViewModel default hanya mendukung konstruktor kosong.
     * Dibuat di [com.smartai.assistant.di.AppContainer] dan digunakan oleh [ChatActivity].
     */
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\u0002\u0010\bJ%\u0010\t\u001a\u0002H\n\"\b\b\u0000\u0010\n*\u00020\u000b2\f\u0010\f\u001a\b\u0012\u0004\u0012\u0002H\n0\rH\u0016\u00a2\u0006\u0002\u0010\u000eR\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000f"}, d2 = {"Lcom/smartai/assistant/ui/chat/ChatViewModel$Factory;", "Landroidx/lifecycle/ViewModelProvider$Factory;", "repository", "Lcom/smartai/assistant/data/repository/ChatRepository;", "aiService", "Lcom/smartai/assistant/data/remote/AiService;", "sessionId", "", "(Lcom/smartai/assistant/data/repository/ChatRepository;Lcom/smartai/assistant/data/remote/AiService;Ljava/lang/String;)V", "create", "T", "Landroidx/lifecycle/ViewModel;", "modelClass", "Ljava/lang/Class;", "(Ljava/lang/Class;)Landroidx/lifecycle/ViewModel;", "app_debug"})
    public static final class Factory implements androidx.lifecycle.ViewModelProvider.Factory {
        @org.jetbrains.annotations.NotNull()
        private final com.smartai.assistant.data.repository.ChatRepository repository = null;
        @org.jetbrains.annotations.NotNull()
        private final com.smartai.assistant.data.remote.AiService aiService = null;
        @org.jetbrains.annotations.NotNull()
        private final java.lang.String sessionId = null;
        
        public Factory(@org.jetbrains.annotations.NotNull()
        com.smartai.assistant.data.repository.ChatRepository repository, @org.jetbrains.annotations.NotNull()
        com.smartai.assistant.data.remote.AiService aiService, @org.jetbrains.annotations.NotNull()
        java.lang.String sessionId) {
            super();
        }
        
        @java.lang.Override()
        @kotlin.Suppress(names = {"UNCHECKED_CAST"})
        @org.jetbrains.annotations.NotNull()
        public <T extends androidx.lifecycle.ViewModel>T create(@org.jetbrains.annotations.NotNull()
        java.lang.Class<T> modelClass) {
            return null;
        }
    }
}