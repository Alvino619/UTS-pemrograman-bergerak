package com.smartai.assistant.ui.history;

/**
 * Layar riwayat percakapan — sekaligus **demo materi background task klasik**.
 *
 * Riwayat dimuat secara asynchronous lewat salah satu dari dua pendekatan:
 * 1. [LoadHistoryAsyncTask] — `android.os.AsyncTask` (deprecated API 30).
 * 2. [com.smartai.assistant.task.HistoryAsyncTaskLoader] +
 *   [HistoryLoaderCallback] — `androidx.loader.content.AsyncTaskLoader` (deprecated API 30).
 *
 * Pendekatan yang dipakai ditentukan [DEFAULT_USE_LOADER], dan bisa ditimpa per-Intent
 * lewat extra [EXTRA_USE_LOADER] sehingga keduanya bisa diuji tanpa mengubah kode:
 * ```kotlin
 * Intent(context, HistoryActivity::class.java)
 *    .putExtra(HistoryActivity.EXTRA_USE_LOADER, false)   // pakai AsyncTask
 * ```
 *
 * ## (a) Kenapa AsyncTask & AsyncTaskLoader digantikan Coroutine/ViewModel
 * - **Tidak sadar lifecycle.** AsyncTask tidak tahu Activity-nya sudah mati → rawan
 *  memory leak dan `IllegalStateException` saat menyentuh View yang sudah hilang.
 *  Penambalannya manual: `WeakReference` + cek `isFinishing` + `cancel(true)` di
 *  `onDestroy()` — semuanya terlihat di file ini.
 * - **Configuration change.** AsyncTask mengulang pekerjaan dari nol setiap rotasi.
 *  Loader memang menyelesaikan itu, tapi dengan API bertele-tele (`onStartLoading`,
 *  `deliverResult`, `onReset`, cache manual) untuk hasil yang di ViewModel cukup
 *  satu baris `stateIn(viewModelScope, ...)`.
 * - **Error handling.** Keduanya tidak punya kanal error: exception harus ditangkap
 *  manual di dalam worker lalu "diselundupkan" lewat field/nilai balik.
 * - **Concurrency.** Semua AsyncTask antre pada satu executor serial (sejak API 13),
 *  sedangkan coroutine bebas memilih Dispatcher dan bisa dikomposisi (`async`, `flow`).
 * - **Reaktivitas.** Keduanya sekali-jalan; Room + `Flow` otomatis memancarkan data
 *  terbaru setiap tabel `chats` berubah — persis yang dipakai [com.smartai.assistant.ui.chat.ChatViewModel].
 *
 * Padanan modern untuk seluruh isi layar ini:
 * ```kotlin
 * // HistoryViewModel
 * val history = repository.getAllMessages()
 *    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
 * // HistoryActivity
 * lifecycleScope.launch {
 *    repeatOnLifecycle(Lifecycle.State.STARTED) {
 *        viewModel.history.collect { adapter.submitList(it) }
 *    }
 * }
 * ```
 *
 * ## (b) Kenapa tetap didemonstrasikan di sini
 * Keduanya adalah materi CPMK "background task klasik" yang dinilai: mahasiswa perlu
 * memahami siklus `onPreExecute → doInBackground → onProgressUpdate → onPostExecute`
 * dan `onCreateLoader → loadInBackground → onLoadFinished → onLoaderReset`, termasuk
 * kelemahannya — karena kelemahan itulah yang melahirkan Coroutine/ViewModel.
 * Kode di layar lain aplikasi ini (Chat, List) sudah memakai pendekatan modern.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000h\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u000b\n\u0002\u0010\u000e\n\u0002\b\b\u0018\u0000 82\u00020\u00012\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00040\u00030\u0002:\u00018B\u0005\u00a2\u0006\u0002\u0010\u0005J\b\u0010\u001c\u001a\u00020\u001dH\u0016J\u0006\u0010\u001e\u001a\u00020\u001dJ\u0012\u0010\u001f\u001a\u00020\u001d2\b\u0010 \u001a\u0004\u0018\u00010!H\u0014J&\u0010\"\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00040\u00030#2\u0006\u0010$\u001a\u00020%2\b\u0010&\u001a\u0004\u0018\u00010!H\u0016J\b\u0010\'\u001a\u00020\u001dH\u0014J*\u0010(\u001a\u00020\u001d2\u0012\u0010)\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00040\u00030#2\f\u0010*\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003H\u0016J\u001c\u0010+\u001a\u00020\u001d2\u0012\u0010)\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00040\u00030#H\u0016J\b\u0010,\u001a\u00020\u0019H\u0016J\b\u0010-\u001a\u00020\u001dH\u0002J\b\u0010.\u001a\u00020\u001dH\u0002J(\u0010/\u001a\u00020\u001d2\f\u0010*\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\u0006\u00100\u001a\u0002012\n\b\u0002\u00102\u001a\u0004\u0018\u000101J\u0006\u00103\u001a\u00020\u001dJ\u000e\u00104\u001a\u00020\u001d2\u0006\u00105\u001a\u00020%J\b\u00106\u001a\u00020\u001dH\u0002J\b\u00107\u001a\u00020\u001dH\u0002R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082.\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082.\u00a2\u0006\u0002\n\u0000R\u001b\u0010\n\u001a\u00020\u000b8BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\u000e\u0010\u000f\u001a\u0004\b\f\u0010\rR\u0016\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e\u00a2\u0006\b\n\u0000\u0012\u0004\b\u0012\u0010\u0005R\u001b\u0010\u0013\u001a\u00020\u00148BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\u0017\u0010\u000f\u001a\u0004\b\u0015\u0010\u0016R\u0014\u0010\u0018\u001a\u00020\u00198BX\u0082\u0004\u00a2\u0006\u0006\u001a\u0004\b\u001a\u0010\u001b\u00a8\u00069"}, d2 = {"Lcom/smartai/assistant/ui/history/HistoryActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "Landroidx/loader/app/LoaderManager$LoaderCallbacks;", "", "Lcom/smartai/assistant/data/local/entity/ChatEntity;", "()V", "adapter", "Lcom/smartai/assistant/ui/history/HistoryAdapter;", "binding", "Lcom/smartai/assistant/databinding/ActivityHistoryBinding;", "chatDao", "Lcom/smartai/assistant/data/local/dao/ChatDao;", "getChatDao", "()Lcom/smartai/assistant/data/local/dao/ChatDao;", "chatDao$delegate", "Lkotlin/Lazy;", "loadTask", "Lcom/smartai/assistant/task/LoadHistoryAsyncTask;", "getLoadTask$annotations", "loaderCallback", "Lcom/smartai/assistant/task/HistoryLoaderCallback;", "getLoaderCallback", "()Lcom/smartai/assistant/task/HistoryLoaderCallback;", "loaderCallback$delegate", "useLoader", "", "getUseLoader", "()Z", "finish", "", "hideLoading", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onCreateLoader", "Landroidx/loader/content/Loader;", "id", "", "args", "onDestroy", "onLoadFinished", "loader", "data", "onLoaderReset", "onSupportNavigateUp", "setupRecyclerView", "showDeleteConfirmation", "showHistory", "source", "", "errorMessage", "showLoading", "showLoadingProgress", "percent", "startAsyncTaskApproach", "startLoaderApproach", "Companion", "app_debug"})
public final class HistoryActivity extends androidx.appcompat.app.AppCompatActivity implements androidx.loader.app.LoaderManager.LoaderCallbacks<java.util.List<? extends com.smartai.assistant.data.local.entity.ChatEntity>> {
    
    /**
     * ID unik Loader di dalam Activity ini (bebas, asal konsisten).
     */
    private static final int HISTORY_LOADER_ID = 100;
    
    /**
     * Intent extra `Boolean` untuk memilih pendekatan saat runtime.
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String EXTRA_USE_LOADER = "extra_use_loader";
    
    /**
     * `true` = AsyncTaskLoader (default), `false` = AsyncTask.
     */
    private static final boolean DEFAULT_USE_LOADER = true;
    private com.smartai.assistant.databinding.ActivityHistoryBinding binding;
    private com.smartai.assistant.ui.history.HistoryAdapter adapter;
    
    /**
     * DAO untuk query sinkron; hanya dipakai jalur AsyncTask.
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy chatDao$delegate = null;
    
    /**
     * Referensi ke task yang sedang berjalan, supaya bisa dibatalkan di [onDestroy].
     * Kewajiban manual seperti ini yang hilang saat memakai `viewModelScope`.
     */
    @org.jetbrains.annotations.Nullable()
    private com.smartai.assistant.task.LoadHistoryAsyncTask loadTask;
    
    /**
     * Implementasi konkret [LoaderManager.LoaderCallbacks] (lihat [HistoryLoaderCallback]).
     * Activity mengimplementasikan interface-nya agar bisa dipakai sebagai
     * `initLoader(..., this)` sesuai pola standar, lalu mendelegasikan ke objek ini.
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy loaderCallback$delegate = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.smartai.assistant.ui.history.HistoryActivity.Companion Companion = null;
    
    public HistoryActivity() {
        super();
    }
    
    /**
     * DAO untuk query sinkron; hanya dipakai jalur AsyncTask.
     */
    private final com.smartai.assistant.data.local.dao.ChatDao getChatDao() {
        return null;
    }
    
    /**
     * Referensi ke task yang sedang berjalan, supaya bisa dibatalkan di [onDestroy].
     * Kewajiban manual seperti ini yang hilang saat memakai `viewModelScope`.
     */
    @kotlin.Suppress(names = {"DEPRECATION"})
    @java.lang.Deprecated()
    private static void getLoadTask$annotations() {
    }
    
    /**
     * Implementasi konkret [LoaderManager.LoaderCallbacks] (lihat [HistoryLoaderCallback]).
     * Activity mengimplementasikan interface-nya agar bisa dipakai sebagai
     * `initLoader(..., this)` sesuai pola standar, lalu mendelegasikan ke objek ini.
     */
    private final com.smartai.assistant.task.HistoryLoaderCallback getLoaderCallback() {
        return null;
    }
    
    private final boolean getUseLoader() {
        return false;
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final void setupRecyclerView() {
    }
    
    /**
     * Menjalankan [LoadHistoryAsyncTask].
     *
     * `execute()` harus dipanggil dari main thread dan hanya boleh sekali per instance —
     * memanggilnya dua kali pada objek yang sama melempar `IllegalStateException`.
     * Karena itu task lama dibatalkan dulu sebelum instance baru dibuat.
     */
    @kotlin.Suppress(names = {"DEPRECATION"})
    private final void startAsyncTaskApproach() {
    }
    
    /**
     * Menginisialisasi Loader lewat `LoaderManager.getInstance(this)`.
     *
     * `initLoader` bersifat idempoten: kalau Loader dengan ID ini sudah ada (misalnya
     * setelah rotasi layar), LoaderManager memakai ulang Loader tersebut dan langsung
     * mengirim hasil cache-nya ke [onLoadFinished] — database tidak di-query ulang.
     */
    private final void startLoaderApproach() {
    }
    
    /**
     * @see HistoryLoaderCallback.onCreateLoader
     */
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public androidx.loader.content.Loader<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> onCreateLoader(int id, @org.jetbrains.annotations.Nullable()
    android.os.Bundle args) {
        return null;
    }
    
    /**
     * @see HistoryLoaderCallback.onLoadFinished
     */
    @java.lang.Override()
    public void onLoadFinished(@org.jetbrains.annotations.NotNull()
    androidx.loader.content.Loader<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> loader, @org.jetbrains.annotations.NotNull()
    java.util.List<com.smartai.assistant.data.local.entity.ChatEntity> data) {
    }
    
    /**
     * @see HistoryLoaderCallback.onLoaderReset
     */
    @java.lang.Override()
    public void onLoaderReset(@org.jetbrains.annotations.NotNull()
    androidx.loader.content.Loader<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> loader) {
    }
    
    /**
     * Menampilkan ProgressBar; dipanggil `onPreExecute()` / `onCreateLoader()`.
     */
    public final void showLoading() {
    }
    
    /**
     * Menyembunyikan ProgressBar tanpa mengubah isi list; dipakai saat task dibatalkan.
     */
    public final void hideLoading() {
    }
    
    /**
     * Memperbarui teks progres di bawah ProgressBar indeterminate.
     * Dipanggil dari `onProgressUpdate()` (main thread).
     *
     * @param percent nilai progres 0..100 dari `publishProgress()`.
     */
    public final void showLoadingProgress(int percent) {
    }
    
    /**
     * Menyembunyikan ProgressBar lalu menampilkan hasil ke RecyclerView.
     * Dipanggil dari `onPostExecute()` / `onLoadFinished()` (keduanya main thread).
     *
     * @param data daftar pesan hasil query.
     * @param source label pendekatan yang dipakai — muncul di Toast & Logcat untuk verifikasi.
     * @param errorMessage pesan error dari worker thread, `null` bila sukses.
     */
    public final void showHistory(@org.jetbrains.annotations.NotNull()
    java.util.List<com.smartai.assistant.data.local.entity.ChatEntity> data, @org.jetbrains.annotations.NotNull()
    java.lang.String source, @org.jetbrains.annotations.Nullable()
    java.lang.String errorMessage) {
    }
    
    /**
     * Membatalkan AsyncTask yang masih berjalan.
     *
     * Tanpa ini, task tetap jalan setelah Activity mati dan (kalau tidak memakai
     * `WeakReference`) menahannya di memori. Coroutine di `viewModelScope`/
     * `lifecycleScope` melakukan pembatalan ini secara otomatis.
     */
    @java.lang.Override()
    @kotlin.Suppress(names = {"DEPRECATION"})
    protected void onDestroy() {
    }
    
    private final void showDeleteConfirmation() {
    }
    
    @java.lang.Override()
    public boolean onSupportNavigateUp() {
        return false;
    }
    
    /**
     * Slide-in dari kiri / slide-out ke kanan saat kembali ke MainActivity.
     */
    @java.lang.Override()
    public void finish() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\t"}, d2 = {"Lcom/smartai/assistant/ui/history/HistoryActivity$Companion;", "", "()V", "DEFAULT_USE_LOADER", "", "EXTRA_USE_LOADER", "", "HISTORY_LOADER_ID", "", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}