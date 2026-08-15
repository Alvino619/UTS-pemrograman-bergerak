package com.smartai.assistant.task;

/**
 * Implementasi [LoaderManager.LoaderCallbacks] untuk riwayat chat — bagian "callback"
 * dari materi AsyncTaskLoader.
 *
 * Kelas ini sengaja dipisah dari Activity dan hanya berbicara lewat lambda
 * ([onLoading]/[onData]/[onReset]), sehingga:
 * - logika callback bisa dipakai ulang oleh Fragment/Activity mana pun, dan
 * - unit-nya mudah dibaca sebagai satu kesatuan siklus Loader.
 *
 * [com.smartai.assistant.ui.history.HistoryActivity] tetap mengimplementasikan
 * `LoaderManager.LoaderCallbacks` (agar bisa memanggil
 * `LoaderManager.getInstance(this).initLoader(id, null, this)` sesuai pola standar),
 * lalu **mendelegasikan** ketiga method-nya ke instance kelas ini.
 *
 * ## Tiga method wajib LoaderCallbacks
 * | Method            | Kapan dipanggil                                            | Thread |
 * |-------------------|------------------------------------------------------------|--------|
 * | [onCreateLoader]  | sekali, saat Loader dengan `id` tsb belum pernah dibuat     | main   |
 * | [onLoadFinished]  | setiap kali Loader mengirim hasil (termasuk setelah rotasi) | main   |
 * | [onLoaderReset]   | saat Loader dibuang permanen — data lama tidak valid lagi   | main   |
 *
 * @param context Context untuk membuat [HistoryAsyncTaskLoader]. Aman menerima Activity:
 *  `Loader` menyimpan `applicationContext`, bukan Activity-nya.
 * @param onLoading Dipanggil saat Loader baru dibuat → UI menampilkan ProgressBar.
 * @param onData Dipanggil saat data siap → UI menyembunyikan ProgressBar & mengisi RecyclerView.
 * @param onReset Dipanggil saat Loader di-reset → UI membuang referensi ke data lama.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00030\u00020\u0001BC\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007\u0012\u0018\u0010\t\u001a\u0014\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00030\u0002\u0012\u0004\u0012\u00020\b0\n\u0012\f\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\b0\u0007\u00a2\u0006\u0002\u0010\fJ&\u0010\r\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00030\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012H\u0016J*\u0010\u0013\u001a\u00020\b2\u0012\u0010\u0014\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00030\u00020\u000e2\f\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00030\u0002H\u0016J\u001c\u0010\u0016\u001a\u00020\b2\u0012\u0010\u0014\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00030\u00020\u000eH\u0016R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R \u0010\t\u001a\u0014\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00030\u0002\u0012\u0004\u0012\u00020\b0\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\b0\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0017"}, d2 = {"Lcom/smartai/assistant/task/HistoryLoaderCallback;", "Landroidx/loader/app/LoaderManager$LoaderCallbacks;", "", "Lcom/smartai/assistant/data/local/entity/ChatEntity;", "context", "Landroid/content/Context;", "onLoading", "Lkotlin/Function0;", "", "onData", "Lkotlin/Function1;", "onReset", "(Landroid/content/Context;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function0;)V", "onCreateLoader", "Landroidx/loader/content/Loader;", "id", "", "args", "Landroid/os/Bundle;", "onLoadFinished", "loader", "data", "onLoaderReset", "app_debug"})
public final class HistoryLoaderCallback implements androidx.loader.app.LoaderManager.LoaderCallbacks<java.util.List<? extends com.smartai.assistant.data.local.entity.ChatEntity>> {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function0<kotlin.Unit> onLoading = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function1<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>, kotlin.Unit> onData = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.jvm.functions.Function0<kotlin.Unit> onReset = null;
    
    public HistoryLoaderCallback(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onLoading, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>, kotlin.Unit> onData, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onReset) {
        super();
    }
    
    /**
     * Berjalan di **main thread**. LoaderManager memanggil ini hanya ketika Loader dengan
     * `id` bersangkutan belum ada — setelah rotasi layar, Loader lama dipakai kembali dan
     * method ini **tidak** dipanggil lagi (inilah keunggulannya atas AsyncTask).
     *
     * @param id ID Loader (lihat `HistoryActivity.HISTORY_LOADER_ID`).
     * @param args Bundle argumen opsional dari `initLoader`; tidak dipakai di sini.
     * @return instance [HistoryAsyncTaskLoader] yang akan dikelola LoaderManager.
     */
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public androidx.loader.content.Loader<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> onCreateLoader(int id, @org.jetbrains.annotations.Nullable()
    android.os.Bundle args) {
        return null;
    }
    
    /**
     * Berjalan di **main thread** setiap kali Loader selesai memuat data — juga dipanggil
     * ulang dengan data cache setelah configuration change, tanpa query database lagi.
     *
     * @param loader Loader pengirim hasil.
     * @param data Daftar pesan hasil `loadInBackground()`.
     */
    @java.lang.Override()
    public void onLoadFinished(@org.jetbrains.annotations.NotNull()
    androidx.loader.content.Loader<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> loader, @org.jetbrains.annotations.NotNull()
    java.util.List<com.smartai.assistant.data.local.entity.ChatEntity> data) {
    }
    
    /**
     * Berjalan di **main thread** ketika Loader di-reset/dibuang (Activity `finish()`,
     * atau `restartLoader`). Data lama dianggap tidak valid lagi, jadi UI harus
     * melepaskan referensinya — di sini: mengosongkan list adapter.
     *
     * @param loader Loader yang baru saja di-reset.
     */
    @java.lang.Override()
    public void onLoaderReset(@org.jetbrains.annotations.NotNull()
    androidx.loader.content.Loader<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> loader) {
    }
}