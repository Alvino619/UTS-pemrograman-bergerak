package com.smartai.assistant.alarm;

/**
 * Menerima alarm harian dari [AlarmScheduler] lalu menampilkan notifikasi pengingat.
 *
 * Notifikasi yang di-tap membuka [ChatActivity] langsung lewat [PendingIntent], lengkap
 * dengan back stack yang benar sehingga tombol Back dari sana menuju MainActivity —
 * bukan keluar aplikasi.
 *
 * ## Registrasi STATIS
 * Receiver ini didaftarkan di `AndroidManifest.xml` (bukan `registerReceiver()`) karena
 * alarm bisa berbunyi kapan saja — termasuk saat aplikasi tidak berjalan sama sekali.
 * Sistem perlu entri Manifest untuk membangunkan aplikasi. `exported="false"` sudah cukup:
 * pengirimnya adalah [android.app.AlarmManager] atas nama aplikasi ini sendiri, bukan app lain.
 * Bandingkan dengan [com.smartai.assistant.receiver.NetworkChangeReceiver] yang justru
 * harus dinamis.
 *
 * ## Pengulangan harian
 * Pada mode presisi ([android.app.AlarmManager.setExactAndAllowWhileIdle]) alarm hanya
 * berbunyi **sekali**, jadi [onReceive] langsung menjadwalkan pengingat berikutnya lewat
 * [AlarmScheduler.rescheduleIfEnabled]. Pada mode `setRepeating`, pemanggilan itu hanya
 * memasang ulang jadwal harian yang sama — tidak menimbulkan alarm ganda karena
 * PendingIntent-nya identik.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \f2\u00020\u0001:\u0001\fB\u0005\u00a2\u0006\u0002\u0010\u0002J\u001c\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0016J\u0010\u0010\t\u001a\u00020\n2\u0006\u0010\u0005\u001a\u00020\u0006H\u0002J\u0010\u0010\u000b\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0002\u00a8\u0006\r"}, d2 = {"Lcom/smartai/assistant/alarm/ReminderAlarmReceiver;", "Landroid/content/BroadcastReceiver;", "()V", "onReceive", "", "context", "Landroid/content/Context;", "intent", "Landroid/content/Intent;", "openChatPendingIntent", "Landroid/app/PendingIntent;", "showReminderNotification", "Companion", "app_debug"})
public final class ReminderAlarmReceiver extends android.content.BroadcastReceiver {
    
    /**
     * Action alarm harian — dipakai [AlarmScheduler] saat membangun PendingIntent.
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String ACTION_DAILY_REMINDER = "com.smartai.assistant.DAILY_REMINDER";
    
    /**
     * Channel notifikasi khusus pengingat, terpisah dari channel sinkronisasi.
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String CHANNEL_ID = "reminder_channel";
    private static final int NOTIFICATION_ID = 2001;
    private static final int REQUEST_CODE_OPEN_CHAT = 2002;
    @org.jetbrains.annotations.NotNull()
    public static final com.smartai.assistant.alarm.ReminderAlarmReceiver.Companion Companion = null;
    
    public ReminderAlarmReceiver() {
        super();
    }
    
    /**
     * Dipanggil sistem di **main thread** saat alarm berbunyi.
     *
     * Isinya harus ringan (batas ~10 detik sebelum ANR): cukup menampilkan notifikasi
     * dan memasang jadwal berikutnya.
     */
    @java.lang.Override()
    public void onReceive(@org.jetbrains.annotations.Nullable()
    android.content.Context context, @org.jetbrains.annotations.Nullable()
    android.content.Intent intent) {
    }
    
    /**
     * Membangun dan menampilkan notifikasi pengingat.
     *
     * Channel dibuat di sini karena receiver bisa jadi titik masuk pertama aplikasi
     * setelah reboot — membuat channel yang sudah ada bersifat no-op, jadi aman.
     */
    private final void showReminderNotification(android.content.Context context) {
    }
    
    /**
     * [PendingIntent] yang membuka [ChatActivity] saat notifikasi di-tap.
     *
     * [TaskStackBuilder] menyisipkan MainActivity sebagai induk (dibaca dari
     * `android:parentActivityName` di Manifest), sehingga back stack-nya wajar:
     * Chat → Back → Main, bukan Chat → Back → keluar aplikasi.
     *
     * `FLAG_IMMUTABLE` wajib sejak Android 12 (API 31); `FLAG_UPDATE_CURRENT` memastikan
     * `sessionId` baru benar-benar terpakai, bukan extras dari notifikasi sebelumnya.
     */
    private final android.app.PendingIntent openChatPendingIntent(android.content.Context context) {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\t"}, d2 = {"Lcom/smartai/assistant/alarm/ReminderAlarmReceiver$Companion;", "", "()V", "ACTION_DAILY_REMINDER", "", "CHANNEL_ID", "NOTIFICATION_ID", "", "REQUEST_CODE_OPEN_CHAT", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}