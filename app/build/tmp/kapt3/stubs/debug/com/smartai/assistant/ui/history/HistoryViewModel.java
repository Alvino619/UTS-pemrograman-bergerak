package com.smartai.assistant.ui.history;

/**
 * State holder untuk tab "Riwayat" ([com.smartai.assistant.ui.main.HistoryFragment]).
 *
 * Ini adalah pendekatan **modern** untuk memuat riwayat: `Flow` dari Room diubah menjadi
 * [LiveData] yang sadar lifecycle. Bandingkan dengan
 * [com.smartai.assistant.ui.history.HistoryActivity] yang sengaja memakai AsyncTask /
 * AsyncTaskLoader sebagai materi background task klasik — keduanya membaca tabel `chats`
 * yang sama, hanya caranya yang berbeda.
 *
 * Keunggulan pendekatan di sini:
 * - **Reaktif.** Room memancarkan list terbaru setiap kali tabel `chats` berubah, jadi
 *  riwayat langsung ikut ter-update setelah chat baru tanpa perlu memuat ulang manual.
 * - **Selamat dari rotasi.** ViewModel bertahan melewati configuration change; data tidak
 *  di-query ulang saat layar diputar.
 * - **Batal otomatis.** `viewModelScope` membatalkan coroutine saat ViewModel dibuang.
 *
 * @param repository Sumber data percakapan (Room), di-supply dari
 *  [com.smartai.assistant.di.AppContainer].
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001:\u0001\rB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\u000b\u001a\u00020\fR\u001d\u0010\u0005\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u00070\u0006\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000e"}, d2 = {"Lcom/smartai/assistant/ui/history/HistoryViewModel;", "Landroidx/lifecycle/ViewModel;", "repository", "Lcom/smartai/assistant/data/repository/ChatRepository;", "(Lcom/smartai/assistant/data/repository/ChatRepository;)V", "history", "Landroidx/lifecycle/LiveData;", "", "Lcom/smartai/assistant/data/local/entity/ChatEntity;", "getHistory", "()Landroidx/lifecycle/LiveData;", "deleteAllHistory", "", "Factory", "app_debug"})
public final class HistoryViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.repository.ChatRepository repository = null;
    
    /**
     * Seluruh riwayat chat dari semua sesi, terurut dari terbaru ke terlama.
     *
     * [catch] menahan error emisi Room agar UI menampilkan daftar kosong alih-alih
     * membuat aplikasi crash.
     */
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.LiveData<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> history = null;
    
    public HistoryViewModel(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.repository.ChatRepository repository) {
        super();
    }
    
    /**
     * Seluruh riwayat chat dari semua sesi, terurut dari terbaru ke terlama.
     *
     * [catch] menahan error emisi Room agar UI menampilkan daftar kosong alih-alih
     * membuat aplikasi crash.
     */
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> getHistory() {
        return null;
    }
    
    /**
     * Menghapus seluruh riwayat percakapan.
     *
     * Tidak perlu memuat ulang daftar setelahnya — [history] adalah `Flow` dari Room,
     * jadi list kosong otomatis dipancarkan begitu tabelnya dikosongkan.
     */
    public final void deleteAllHistory() {
    }
    
    /**
     * Factory untuk menyuntikkan [ChatRepository] — ViewModel bawaan hanya mendukung
     * konstruktor kosong.
     */
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J%\u0010\u0005\u001a\u0002H\u0006\"\b\b\u0000\u0010\u0006*\u00020\u00072\f\u0010\b\u001a\b\u0012\u0004\u0012\u0002H\u00060\tH\u0016\u00a2\u0006\u0002\u0010\nR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000b"}, d2 = {"Lcom/smartai/assistant/ui/history/HistoryViewModel$Factory;", "Landroidx/lifecycle/ViewModelProvider$Factory;", "repository", "Lcom/smartai/assistant/data/repository/ChatRepository;", "(Lcom/smartai/assistant/data/repository/ChatRepository;)V", "create", "T", "Landroidx/lifecycle/ViewModel;", "modelClass", "Ljava/lang/Class;", "(Ljava/lang/Class;)Landroidx/lifecycle/ViewModel;", "app_debug"})
    public static final class Factory implements androidx.lifecycle.ViewModelProvider.Factory {
        @org.jetbrains.annotations.NotNull()
        private final com.smartai.assistant.data.repository.ChatRepository repository = null;
        
        public Factory(@org.jetbrains.annotations.NotNull()
        com.smartai.assistant.data.repository.ChatRepository repository) {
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