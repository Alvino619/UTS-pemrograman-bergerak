package com.smartai.assistant.receiver;

/**
 * Menangkap `ACTION_BOOT_COMPLETED` — broadcast yang dikirim sistem satu kali setelah
 * perangkat selesai booting — untuk **menjadwalkan ulang alarm pengingat** milik aplikasi.
 *
 * ## Kenapa receiver ini perlu ada
 * Semua alarm [android.app.AlarmManager] **dihapus sistem saat perangkat dimatikan**.
 * Tanpa BootReceiver, pengingat yang sudah dipasang pengguna diam-diam hilang setelah
 * ponsel di-restart dan tidak akan pernah berbunyi lagi.
 *
 * ## Registrasi STATIS — kebalikan dari [NetworkChangeReceiver]
 * Receiver ini **harus** didaftarkan di `AndroidManifest.xml`, bukan lewat
 * `registerReceiver()`:
 * - Saat `BOOT_COMPLETED` dikirim, aplikasi belum berjalan sama sekali. Registrasi dinamis
 *  membutuhkan kode yang sedang hidup — tidak mungkin terpenuhi di titik ini.
 * - Registrasi statis membuat sistem **membangunkan** aplikasi khusus untuk menyampaikan
 *  broadcast tersebut.
 * - `BOOT_COMPLETED` adalah salah satu broadcast yang **dikecualikan** dari larangan
 *  broadcast implisit Android 8.0, justru karena kebutuhan seperti ini.
 *
 * Syarat tambahan:
 * 1. Permission `android.permission.RECEIVE_BOOT_COMPLETED` di Manifest.
 * 2. `android:exported="true"` pada `<receiver>` — pengirimnya adalah sistem, proses lain.
 * 3. Pengguna harus pernah membuka aplikasi minimal sekali sejak install; app yang berada
 *   dalam *stopped state* tidak menerima broadcast apa pun.
 *
 * ## Batas waktu eksekusi
 * [onReceive] berjalan di main thread dan hanya boleh berlangsung singkat (~10 detik
 * sebelum ANR). Menjadwalkan ulang alarm adalah operasi ringan sehingga aman dilakukan
 * langsung di sini; kalau butuh kerja berat, pakai `WorkManager` atau Service.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u001c\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0016\u00a8\u0006\t"}, d2 = {"Lcom/smartai/assistant/receiver/BootReceiver;", "Landroid/content/BroadcastReceiver;", "()V", "onReceive", "", "context", "Landroid/content/Context;", "intent", "Landroid/content/Intent;", "app_debug"})
public final class BootReceiver extends android.content.BroadcastReceiver {
    
    public BootReceiver() {
        super();
    }
    
    /**
     * Dipanggil sistem setelah perangkat selesai boot.
     *
     * Action tetap divalidasi — receiver statis bisa saja menerima Intent lain jika
     * IntentFilter-nya diperluas di kemudian hari.
     */
    @java.lang.Override()
    public void onReceive(@org.jetbrains.annotations.Nullable()
    android.content.Context context, @org.jetbrains.annotations.Nullable()
    android.content.Intent intent) {
    }
}