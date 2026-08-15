package com.smartai.assistant.receiver;

/**
 * Menangkap **broadcast kustom** [ACTION_SYNC_COMPLETE] yang dikirim aplikasi ini sendiri
 * setelah sinkronisasi data selesai, lalu meneruskannya ke UI untuk ditampilkan sebagai
 * Snackbar "Sinkronisasi data selesai".
 *
 * ## Alur broadcast kustom
 * ```
 * Pengirim (ListActivity; nanti: SyncService)
 *   └─ sendBroadcast(SyncCompleteReceiver.newIntent(context, itemCount))
 *         └─ sistem mencocokkan action dengan IntentFilter receiver terdaftar
 *               └─ SyncCompleteReceiver.onReceive()  ← main thread
 *                     └─ listener.onSyncComplete(itemCount)  → Snackbar di Activity
 * ```
 *
 * ## Kenapa `setPackage()` wajib di [newIntent]
 * Sejak Android 8.0 (API 26) broadcast **implisit** (Intent hanya berisi action, tanpa
 * target) tidak lagi dikirim ke receiver statis app lain, dan mengirimkannya ke seluruh
 * sistem juga membocorkan data aplikasi. `setPackage(context.packageName)` membuat
 * broadcast ini hanya beredar di dalam aplikasi sendiri — pengganti aman untuk
 * `LocalBroadcastManager` yang sudah deprecated.
 *
 * Receiver ini didaftarkan **dinamis** (bukan Manifest) karena hasilnya berupa Snackbar:
 * tidak ada gunanya membangunkan aplikasi untuk menampilkan pesan di layar yang tidak
 * terlihat. Bandingkan dengan [BootReceiver] yang harus statis.
 *
 * @param listener Dipanggil saat broadcast diterima.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 \u000f2\u00020\u0001:\u0002\u000f\u0010B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u001c\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0016J\u000e\u0010\r\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nJ\u000e\u0010\u000e\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nR\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0011"}, d2 = {"Lcom/smartai/assistant/receiver/SyncCompleteReceiver;", "Landroid/content/BroadcastReceiver;", "listener", "Lcom/smartai/assistant/receiver/SyncCompleteReceiver$SyncCompleteListener;", "(Lcom/smartai/assistant/receiver/SyncCompleteReceiver$SyncCompleteListener;)V", "isRegistered", "", "onReceive", "", "context", "Landroid/content/Context;", "intent", "Landroid/content/Intent;", "register", "unregister", "Companion", "SyncCompleteListener", "app_debug"})
public final class SyncCompleteReceiver extends android.content.BroadcastReceiver {
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.receiver.SyncCompleteReceiver.SyncCompleteListener listener = null;
    
    /**
     * Action broadcast kustom milik aplikasi ini.
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String ACTION_SYNC_COMPLETE = "com.smartai.assistant.SYNC_COMPLETE";
    
    /**
     * Extra: jumlah item yang berhasil disinkronkan.
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String EXTRA_ITEM_COUNT = "com.smartai.assistant.extra.ITEM_COUNT";
    private boolean isRegistered = false;
    @org.jetbrains.annotations.NotNull()
    public static final com.smartai.assistant.receiver.SyncCompleteReceiver.Companion Companion = null;
    
    public SyncCompleteReceiver(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.receiver.SyncCompleteReceiver.SyncCompleteListener listener) {
        super();
    }
    
    /**
     * Registrasi dinamis. `RECEIVER_NOT_EXPORTED` di sini **wajib** sejak Android 14
     * (API 34) karena [ACTION_SYNC_COMPLETE] bukan broadcast sistem — tanpa flag,
     * aplikasi crash dengan `SecurityException` saat registrasi.
     */
    public final void register(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    /**
     * Melepas receiver — wajib berpasangan dengan [register] agar tidak bocor.
     */
    public final void unregister(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    /**
     * Dipanggil sistem di **main thread** saat broadcast [ACTION_SYNC_COMPLETE] diterima.
     *
     * Action tetap dicek meskipun IntentFilter sudah menyaring — kebiasaan aman karena
     * satu receiver bisa saja didaftarkan untuk beberapa action sekaligus.
     */
    @java.lang.Override()
    public void onReceive(@org.jetbrains.annotations.Nullable()
    android.content.Context context, @org.jetbrains.annotations.Nullable()
    android.content.Intent intent) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0006\u0010\u0006\u001a\u00020\u0007J\u0016\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rR\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000e"}, d2 = {"Lcom/smartai/assistant/receiver/SyncCompleteReceiver$Companion;", "", "()V", "ACTION_SYNC_COMPLETE", "", "EXTRA_ITEM_COUNT", "intentFilter", "Landroid/content/IntentFilter;", "newIntent", "Landroid/content/Intent;", "context", "Landroid/content/Context;", "itemCount", "", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        /**
         * Membuat Intent broadcast yang siap dikirim lewat `context.sendBroadcast(...)`.
         *
         * @param context Dipakai mengambil `packageName` agar broadcast tidak keluar dari app.
         * @param itemCount Jumlah item hasil sinkronisasi.
         */
        @org.jetbrains.annotations.NotNull()
        public final android.content.Intent newIntent(@org.jetbrains.annotations.NotNull()
        android.content.Context context, int itemCount) {
            return null;
        }
        
        /**
         * Filter yang dipakai saat registrasi dinamis.
         */
        @org.jetbrains.annotations.NotNull()
        public final android.content.IntentFilter intentFilter() {
            return null;
        }
    }
    
    /**
     * Kontrak ke UI; `fun interface` agar bisa ditulis sebagai lambda.
     */
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0000\b\u00e6\u0080\u0001\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&\u00a8\u0006\u0006"}, d2 = {"Lcom/smartai/assistant/receiver/SyncCompleteReceiver$SyncCompleteListener;", "", "onSyncComplete", "", "itemCount", "", "app_debug"})
    public static abstract interface SyncCompleteListener {
        
        /**
         * @param itemCount Jumlah item yang tersinkronkan; `0` bila tidak diketahui.
         */
        public abstract void onSyncComplete(int itemCount);
    }
}