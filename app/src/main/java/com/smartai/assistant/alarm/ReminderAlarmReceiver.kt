package com.smartai.assistant.alarm

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.TaskStackBuilder
import androidx.core.content.ContextCompat
import com.smartai.assistant.R
import com.smartai.assistant.data.local.PreferenceManager
import com.smartai.assistant.ui.chat.ChatActivity
import timber.log.Timber
import java.util.UUID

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
class ReminderAlarmReceiver : BroadcastReceiver() {

    companion object {
        /** Action alarm harian — dipakai [AlarmScheduler] saat membangun PendingIntent. */
        const val ACTION_DAILY_REMINDER = "com.smartai.assistant.DAILY_REMINDER"

        /** Channel notifikasi khusus pengingat, terpisah dari channel sinkronisasi. */
        const val CHANNEL_ID = "reminder_channel"

        private const val NOTIFICATION_ID = 2001
        private const val REQUEST_CODE_OPEN_CHAT = 2002
    }

    /**
     * Dipanggil sistem di **main thread** saat alarm berbunyi.
     *
     * Isinya harus ringan (batas ~10 detik sebelum ANR): cukup menampilkan notifikasi
     * dan memasang jadwal berikutnya.
     */
    override fun onReceive(context: Context?, intent: Intent?) {
        val ctx = context ?: return
        Timber.d(
            "ReminderAlarmReceiver#onReceive action=%s, thread=%s",
            intent?.action, Thread.currentThread().name
        )

        showReminderNotification(ctx)

        // Alarm presisi hanya berbunyi sekali → pasang jadwal untuk besok.
        AlarmScheduler.rescheduleIfEnabled(ctx)
    }

    /**
     * Membangun dan menampilkan notifikasi pengingat.
     *
     * Channel dibuat di sini karena receiver bisa jadi titik masuk pertama aplikasi
     * setelah reboot — membuat channel yang sudah ada bersifat no-op, jadi aman.
     */
    private fun showReminderNotification(context: Context) {
        val notificationManager = NotificationManagerCompat.from(context)

        // Channel wajib sejak Android 8.0 (API 26). IMPORTANCE_DEFAULT dipilih (bukan LOW
        // seperti channel sinkronisasi) agar pengingat muncul dengan suara — ini notifikasi
        // yang memang menuntut perhatian pengguna.
        notificationManager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.reminder_channel_name))
                .setDescription(context.getString(R.string.reminder_channel_description))
                .build()
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_history)
            .setContentTitle(context.getString(R.string.reminder_notification_title))
            .setContentText(context.getString(R.string.reminder_notification_text))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(context.getString(R.string.reminder_notification_text))
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)                        // hilang sendiri setelah di-tap
            .setContentIntent(openChatPendingIntent(context))
            .build()

        // Android 13+ (API 33): POST_NOTIFICATIONS adalah izin runtime yang bisa dicabut
        // kapan saja lewat Settings, jadi statusnya dicek ulang di sini — bukan hanya saat
        // SettingsActivity memasang alarm.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            Timber.w("Izin POST_NOTIFICATIONS tidak ada — pengingat tidak ditampilkan")
            return
        }

        // Pengguna juga bisa mematikan notifikasi aplikasi/channel tanpa mencabut izin.
        if (!notificationManager.areNotificationsEnabled()) {
            Timber.w("Notifikasi dinonaktifkan pengguna — pengingat tidak ditampilkan")
            return
        }

        notificationManager.notify(NOTIFICATION_ID, notification)
        Timber.d("Notifikasi pengingat ditampilkan")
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
    private fun openChatPendingIntent(context: Context): PendingIntent {
        val userName = PreferenceManager.getInstance(context).getUserName()
            ?: context.getString(R.string.default_user_name)

        val chatIntent = Intent(context, ChatActivity::class.java).apply {
            putExtra(ChatActivity.EXTRA_USER_NAME, userName)
            putExtra(ChatActivity.EXTRA_SESSION_ID, UUID.randomUUID().toString())
        }

        return TaskStackBuilder.create(context)
            .addNextIntentWithParentStack(chatIntent)
            .getPendingIntent(
                REQUEST_CODE_OPEN_CHAT,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )!!
    }
}
