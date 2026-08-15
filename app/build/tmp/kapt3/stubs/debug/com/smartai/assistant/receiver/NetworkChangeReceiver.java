package com.smartai.assistant.receiver;

/**
 * Menangkap broadcast sistem `CONNECTIVITY_ACTION` lalu meneruskan status koneksi terbaru
 * ke layar yang sedang aktif — dipakai [com.smartai.assistant.ui.chat.ChatActivity] untuk
 * memperbarui banner "Mode Offline" secara real-time.
 *
 * ## Registrasi STATIS vs DINAMIS
 *
 * | Aspek            | Statis (`<receiver>` di Manifest)                | Dinamis (`registerReceiver()`)                    |
 * |------------------|--------------------------------------------------|---------------------------------------------------|
 * | Didaftarkan di   | `AndroidManifest.xml`, saat aplikasi di-install   | kode Kotlin, saat runtime                         |
 * | Masa hidup       | selalu aktif — app dibangunkan meski tidak jalan  | hanya selama pemanggil `unregister` belum dipanggil |
 * | Butuh dilepas?   | tidak                                             | **wajib** `unregisterReceiver()`, kalau tidak bocor |
 * | Cocok untuk      | event langka & penting (mis. `BOOT_COMPLETED`)    | event sering yang hanya relevan saat UI terlihat  |
 *
 * **Kenapa receiver ini harus dinamis:** sejak Android 7.0 (API 24) `CONNECTIVITY_ACTION`
 * tidak lagi dikirim ke receiver yang didaftarkan lewat Manifest, dan sejak Android 8.0
 * (API 26) hampir semua broadcast implisit ikut diblokir untuk registrasi statis. Tujuannya
 * menghemat baterai: dulu setiap kali WiFi berganti, puluhan app sekaligus dibangunkan.
 * Jadi satu-satunya cara menerima event ini adalah [register] saat layar aktif dan
 * [unregister] saat layar tidak terlihat lagi.
 *
 * Bandingkan dengan [BootReceiver] yang justru **harus** statis — lihat penjelasannya di sana.
 *
 * ## Cara memakai (lihat ChatActivity)
 * ```kotlin
 * private val networkReceiver = NetworkChangeReceiver { isAvailable, type ->
 *    // dipanggil di main thread — aman menyentuh View
 * }
 * override fun onResume() { super.onResume(); networkReceiver.register(this) }
 * override fun onPause()  { networkReceiver.unregister(this); super.onPause() }
 * ```
 *
 * ## Kenapa callback interface, bukan LocalBroadcastManager
 * `LocalBroadcastManager` (androidx.localbroadcastmanager) sudah **deprecated** — dokumentasi
 * resminya menganjurkan observable (LiveData/Flow) atau callback langsung, karena
 * LocalBroadcastManager hanyalah event bus dalam-proses dengan biaya serialisasi Intent
 * tanpa manfaat lintas-proses. Di sini hasilnya diteruskan lewat [ConnectionChangeListener]
 * ke Activity, yang kemudian menyimpannya di LiveData ViewModel.
 *
 * @param listener Dipanggil setiap kali status koneksi berubah.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 \u000f2\u00020\u0001:\u0002\u000f\u0010B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u001c\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\fH\u0016J\u000e\u0010\r\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nJ\u000e\u0010\u000e\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nR\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0011"}, d2 = {"Lcom/smartai/assistant/receiver/NetworkChangeReceiver;", "Landroid/content/BroadcastReceiver;", "listener", "Lcom/smartai/assistant/receiver/NetworkChangeReceiver$ConnectionChangeListener;", "(Lcom/smartai/assistant/receiver/NetworkChangeReceiver$ConnectionChangeListener;)V", "isRegistered", "", "onReceive", "", "context", "Landroid/content/Context;", "intent", "Landroid/content/Intent;", "register", "unregister", "Companion", "ConnectionChangeListener", "app_debug"})
public final class NetworkChangeReceiver extends android.content.BroadcastReceiver {
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.receiver.NetworkChangeReceiver.ConnectionChangeListener listener = null;
    
    /**
     * Penanda apakah receiver sedang terdaftar.
     *
     * Memanggil `unregisterReceiver()` untuk receiver yang tidak terdaftar melempar
     * `IllegalArgumentException`, dan mendaftar dua kali membuat [onReceive] terpanggil
     * ganda — flag ini menjaga [register]/[unregister] tetap berpasangan.
     */
    private boolean isRegistered = false;
    @org.jetbrains.annotations.NotNull()
    public static final com.smartai.assistant.receiver.NetworkChangeReceiver.Companion Companion = null;
    
    public NetworkChangeReceiver(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.receiver.NetworkChangeReceiver.ConnectionChangeListener listener) {
        super();
    }
    
    /**
     * Mendaftarkan receiver secara **dinamis**. Idempoten — aman dipanggil berulang.
     *
     * `RECEIVER_NOT_EXPORTED` memberi tahu sistem bahwa receiver ini tidak menerima
     * broadcast dari aplikasi lain. Sejak Android 13/14 flag ini wajib untuk receiver
     * dinamis; [ContextCompat.registerReceiver] menanganinya lintas versi.
     *
     * @param context Context Activity yang sedang aktif.
     */
    public final void register(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    /**
     * Melepas receiver. **Wajib** dipanggil berpasangan dengan [register] —
     * receiver yang tidak dilepas menahan Activity di memori (memory leak) dan
     * memicu `IntentReceiverLeaked` di Logcat.
     *
     * @param context Context yang sama dengan yang dipakai saat [register].
     */
    public final void unregister(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    /**
     * Dipanggil sistem di **main thread** saat status konektivitas berubah.
     *
     * Intent-nya sendiri tidak dipercaya sebagai sumber kebenaran (extra `EXTRA_NO_CONNECTIVITY`
     * sudah deprecated dan bisa menyesatkan pada perangkat multi-jaringan). Yang dipakai adalah
     * pembacaan langsung lewat [NetworkUtils.isNetworkAvailable].
     *
     * **Penting:** `onReceive` berjalan di main thread dan dibatasi ~10 detik sebelum sistem
     * menganggap app ANR — jadi isinya harus ringan. Pekerjaan berat harus dipindahkan ke
     * Service/WorkManager.
     */
    @java.lang.Override()
    public void onReceive(@org.jetbrains.annotations.Nullable()
    android.content.Context context, @org.jetbrains.annotations.Nullable()
    android.content.Intent intent) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0006\u0010\u0003\u001a\u00020\u0004\u00a8\u0006\u0005"}, d2 = {"Lcom/smartai/assistant/receiver/NetworkChangeReceiver$Companion;", "", "()V", "intentFilter", "Landroid/content/IntentFilter;", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        /**
         * Filter untuk broadcast perubahan konektivitas.
         *
         * `CONNECTIVITY_ACTION` deprecated sejak API 28 — penggantinya
         * [ConnectivityManager.registerDefaultNetworkCallback]. Broadcast-nya sendiri
         * masih dikirim ke receiver dinamis, jadi tetap berfungsi dan dipakai di sini
         * sebagai materi BroadcastReceiver.
         */
        @kotlin.Suppress(names = {"DEPRECATION"})
        @org.jetbrains.annotations.NotNull()
        public final android.content.IntentFilter intentFilter() {
            return null;
        }
    }
    
    /**
     * Kontrak antara receiver dan layar yang menampilkannya.
     *
     * `fun interface` (SAM) sehingga bisa ditulis sebagai lambda di sisi Activity.
     */
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u00e6\u0080\u0001\u0018\u00002\u00020\u0001J\u0018\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&\u00a8\u0006\b"}, d2 = {"Lcom/smartai/assistant/receiver/NetworkChangeReceiver$ConnectionChangeListener;", "", "onConnectionChanged", "", "isAvailable", "", "connectionType", "", "app_debug"})
    public static abstract interface ConnectionChangeListener {
        
        /**
         * @param isAvailable `true` jika ada internet tervalidasi.
         * @param connectionType "WiFi", "Seluler", atau "Tidak Ada Koneksi".
         */
        public abstract void onConnectionChanged(boolean isAvailable, @org.jetbrains.annotations.NotNull()
        java.lang.String connectionType);
    }
}