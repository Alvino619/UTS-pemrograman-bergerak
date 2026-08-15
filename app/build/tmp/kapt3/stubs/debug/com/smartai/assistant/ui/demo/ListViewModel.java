package com.smartai.assistant.ui.demo;

/**
 * State holder untuk [ListActivity] — memindahkan pengelolaan data CRUD ([ItemRepository],
 * SQLite lokal) dan sinkronisasi REST ([ItemRemoteRepository]) keluar dari Activity, ke
 * ViewModel yang **survive configuration changes** (mis. rotasi layar). ListActivity hanya
 * perlu `observe()` state di sini, tidak perlu query ulang secara manual.
 *
 * ## LiveData vs MutableLiveData
 * Tiap state (`items`, `isLoading`, `errorMessage`, dst.) punya dua deklarasi:
 * - `_items` (privat, [MutableLiveData]) — satu-satunya cara mengubah nilainya, hanya boleh
 *  diakses dari dalam ViewModel ini (lewat `.value =`).
 * - `items` (publik, [LiveData] biasa — read-only) — yang diamati Activity/Fragment lewat
 *  `.observe()`. [LiveData] tidak punya method untuk mengubah nilai (tidak ada `.value =`),
 *  jadi meng-ekspos tipe ini "memaksa" UI hanya boleh **membaca**, bukan menulis state.
 *  Ini mencegah bug klasik: Activity mengubah data secara langsung lalu ViewModel jadi
 *  tidak tahu-menahu (state di dua tempat, gampang tidak sinkron).
 *
 * ## Pola local-first, remote best-effort
 * SQLite via [localRepository] tetap satu-satunya sumber data yang ditampilkan RecyclerView
 * ([items]). REST API ([remoteRepository]) dipakai untuk:
 * 1. [fetchFromServer] — GET data contoh dari server lalu simpan sebagai baris baru di SQLite.
 * 2. [pushCreate]/[pushUpdate]/[pushDelete] — replikasi perubahan lokal ke server di
 *   background. Gagal/tidak ada internet tidak membatalkan perubahan lokal yang sudah
 *   sukses — cukup dilaporkan lewat [syncMessage] (state terpisah dari [errorMessage]
 *   karena keduanya mewakili proses yang berbeda: CRUD lokal vs sinkronisasi server).
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0010\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0006\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u0016\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020\u00102\u0006\u0010#\u001a\u00020\u000bJ\u0016\u0010$\u001a\u00020!2\u0006\u0010\"\u001a\u00020\u00102\u0006\u0010#\u001a\u00020\u000bJ\u000e\u0010%\u001a\u00020!2\u0006\u0010#\u001a\u00020\u000bJ\u0006\u0010&\u001a\u00020!J\u0006\u0010\'\u001a\u00020!J7\u0010(\u001a\u00020!2\u0006\u0010#\u001a\u00020\u000b2 \u0010)\u001a\u001c\b\u0001\u0012\u000e\u0012\f\u0012\b\u0012\u0006\u0012\u0002\b\u00030,0+\u0012\u0006\u0012\u0004\u0018\u00010-0*H\u0002\u00a2\u0006\u0002\u0010.J\u0018\u0010/\u001a\u00020!2\u0006\u0010\"\u001a\u00020\u00102\u0006\u0010#\u001a\u00020\u000bH\u0002J\u0018\u00100\u001a\u00020!2\u0006\u0010\"\u001a\u00020\u00102\u0006\u0010#\u001a\u00020\u000bH\u0002J\u0018\u00101\u001a\u00020!2\u0006\u0010\"\u001a\u00020\u00102\u0006\u0010#\u001a\u00020\u000bH\u0002J\u0016\u00102\u001a\u00020!2\u0006\u0010\"\u001a\u00020\u00102\u0006\u0010#\u001a\u00020\u000bR\u0016\u0010\u0007\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\t0\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001c\u0010\n\u001a\u0010\u0012\f\u0012\n \f*\u0004\u0018\u00010\u000b0\u000b0\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001c\u0010\r\u001a\u0010\u0012\f\u0012\n \f*\u0004\u0018\u00010\u000b0\u000b0\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u000f0\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u0011\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00120\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u0013\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\t0\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u0014\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\t0\u00158F\u00a2\u0006\u0006\u001a\u0004\b\u0016\u0010\u0017R\u0017\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u000b0\u00158F\u00a2\u0006\u0006\u001a\u0004\b\u0018\u0010\u0017R\u0017\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u000b0\u00158F\u00a2\u0006\u0006\u001a\u0004\b\u0019\u0010\u0017R\u001d\u0010\u001a\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u000f0\u00158F\u00a2\u0006\u0006\u001a\u0004\b\u001b\u0010\u0017R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u001c\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00120\u00158F\u00a2\u0006\u0006\u001a\u0004\b\u001d\u0010\u0017R\u0019\u0010\u001e\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\t0\u00158F\u00a2\u0006\u0006\u001a\u0004\b\u001f\u0010\u0017\u00a8\u00063"}, d2 = {"Lcom/smartai/assistant/ui/demo/ListViewModel;", "Landroidx/lifecycle/ViewModel;", "remoteRepository", "Lcom/smartai/assistant/data/repository/ItemRemoteRepository;", "localRepository", "Lcom/smartai/assistant/data/repository/ItemRepository;", "(Lcom/smartai/assistant/data/repository/ItemRemoteRepository;Lcom/smartai/assistant/data/repository/ItemRepository;)V", "_errorMessage", "Landroidx/lifecycle/MutableLiveData;", "", "_isLoading", "", "kotlin.jvm.PlatformType", "_isSyncing", "_items", "", "Lcom/smartai/assistant/ui/demo/DemoItem;", "_syncCompletedCount", "", "_syncMessage", "errorMessage", "Landroidx/lifecycle/LiveData;", "getErrorMessage", "()Landroidx/lifecycle/LiveData;", "isLoading", "isSyncing", "items", "getItems", "syncCompletedCount", "getSyncCompletedCount", "syncMessage", "getSyncMessage", "addItem", "", "item", "hasInternet", "deleteItem", "fetchFromServer", "loadItems", "onSyncCompletedHandled", "pushChange", "call", "Lkotlin/Function1;", "Lkotlin/coroutines/Continuation;", "Lcom/smartai/assistant/data/remote/ApiResult;", "", "(ZLkotlin/jvm/functions/Function1;)V", "pushCreate", "pushDelete", "pushUpdate", "updateItem", "app_debug"})
public final class ListViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.repository.ItemRemoteRepository remoteRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.repository.ItemRepository localRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.MutableLiveData<java.util.List<com.smartai.assistant.ui.demo.DemoItem>> _items = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.MutableLiveData<java.lang.Boolean> _isLoading = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.MutableLiveData<java.lang.String> _errorMessage = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.MutableLiveData<java.lang.Boolean> _isSyncing = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.MutableLiveData<java.lang.String> _syncMessage = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.lifecycle.MutableLiveData<java.lang.Integer> _syncCompletedCount = null;
    
    public ListViewModel(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.repository.ItemRemoteRepository remoteRepository, @org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.repository.ItemRepository localRepository) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<java.util.List<com.smartai.assistant.ui.demo.DemoItem>> getItems() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<java.lang.Boolean> isLoading() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<java.lang.String> getErrorMessage() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<java.lang.Boolean> isSyncing() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<java.lang.String> getSyncMessage() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final androidx.lifecycle.LiveData<java.lang.Integer> getSyncCompletedCount() {
        return null;
    }
    
    /**
     * Menandai event [syncCompletedCount] sudah diproses UI.
     */
    public final void onSyncCompletedHandled() {
    }
    
    /**
     * READ — `SELECT * FROM item` lewat [ItemRepository.getAll], perbarui [items].
     */
    public final void loadItems() {
    }
    
    /**
     * CREATE — insert lokal, refresh [items], lalu replikasi ke server (best-effort).
     */
    public final void addItem(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.ui.demo.DemoItem item, boolean hasInternet) {
    }
    
    /**
     * UPDATE — update lokal, refresh [items], lalu replikasi ke server (best-effort).
     */
    public final void updateItem(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.ui.demo.DemoItem item, boolean hasInternet) {
    }
    
    /**
     * DELETE — delete lokal, refresh [items], lalu replikasi ke server (best-effort).
     *
     * Menerima [DemoItem] lengkap (bukan cuma `id: Long`) karena caller (ListActivity) sudah
     * memegangnya dari item RecyclerView yang di-tap/di-swipe — menghindari query tambahan
     * ke SQLite hanya untuk mendapatkan `nama` (pesan Snackbar) dan data buat push ke REST API.
     */
    public final void deleteItem(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.ui.demo.DemoItem item, boolean hasInternet) {
    }
    
    /**
     * GET items dari server, lalu simpan tiap hasil sebagai baris baru di SQLite lokal.
     */
    public final void fetchFromServer(boolean hasInternet) {
    }
    
    private final void pushCreate(com.smartai.assistant.ui.demo.DemoItem item, boolean hasInternet) {
    }
    
    private final void pushUpdate(com.smartai.assistant.ui.demo.DemoItem item, boolean hasInternet) {
    }
    
    private final void pushDelete(com.smartai.assistant.ui.demo.DemoItem item, boolean hasInternet) {
    }
    
    private final void pushChange(boolean hasInternet, kotlin.jvm.functions.Function1<? super kotlin.coroutines.Continuation<? super com.smartai.assistant.data.remote.ApiResult<?>>, ? extends java.lang.Object> call) {
    }
}