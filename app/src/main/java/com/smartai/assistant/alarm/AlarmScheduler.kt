package com.smartai.assistant.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.smartai.assistant.data.local.PreferenceManager
import timber.log.Timber
import java.util.Calendar

/**
 * Penjadwal pengingat harian berbasis [AlarmManager].
 *
 * Semua titik masuk penjadwalan alarm aplikasi ada di sini — [ReminderAlarmReceiver],
 * [com.smartai.assistant.receiver.BootReceiver], dan
 * [com.smartai.assistant.ui.settings.SettingsActivity] cukup memanggil object ini.
 *
 * ## setRepeating() vs setExactAndAllowWhileIdle()
 *
 * | Aspek                | [AlarmManager.setRepeating]                    | [AlarmManager.setExactAndAllowWhileIdle]                 |
 * |----------------------|------------------------------------------------|----------------------------------------------------------|
 * | Presisi              | **tidak presisi** sejak API 19 — sistem menggeser & menggabungkan alarm beberapa aplikasi | presisi ke menit yang diminta               |
 * | Doze mode            | ditunda sampai jendela pemeliharaan berikutnya | **menembus** Doze (satu alarm per ±9 menit per app)      |
 * | Pengulangan          | otomatis tiap [AlarmManager.INTERVAL_DAY]      | **sekali jalan** — harus dijadwalkan ulang manual         |
 * | Baterai              | hemat (alarm dikelompokkan sistem)             | lebih boros, karena membangunkan perangkat tepat waktu    |
 * | Izin (Android 12+)   | tidak perlu                                    | butuh `SCHEDULE_EXACT_ALARM` / `canScheduleExactAlarms()` |
 *
 * Strategi di aplikasi ini: **pakai yang presisi bila diizinkan, jatuh ke yang hemat bila
 * tidak**. Kalau [AlarmManager.canScheduleExactAlarms] mengembalikan `true`, alarm dipasang
 * dengan `setExactAndAllowWhileIdle` dan [ReminderAlarmReceiver] menjadwalkan ulang untuk
 * besok setiap kali alarm berbunyi (konsekuensi "sekali jalan" di tabel atas). Kalau izin
 * belum ada, `setRepeating` dipakai — pengingat mungkin meleset beberapa menit, tapi tetap
 * berulang tiap hari tanpa perlu izin khusus.
 *
 * ## Alarm tidak bertahan melewati reboot
 * Sistem membuang seluruh alarm saat perangkat dimatikan, jadi [rescheduleIfEnabled]
 * dipanggil dari [com.smartai.assistant.receiver.BootReceiver] setiap kali perangkat
 * menyala kembali.
 */
object AlarmScheduler {

    /**
     * Request code [PendingIntent] alarm harian.
     *
     * Nilainya harus **konstan**: [PendingIntent] dianggap "sama" bila action, komponen,
     * data, dan request code-nya sama (extras tidak ikut dibandingkan). Kesamaan inilah
     * yang membuat [cancelReminder] bisa menemukan dan membatalkan alarm yang sudah dipasang.
     */
    private const val REQUEST_CODE_DAILY_REMINDER = 2001

    /**
     * Menjadwalkan pengingat harian pada jam & menit yang dipilih pengguna.
     *
     * Alarm lama dengan request code yang sama otomatis tergantikan
     * (`FLAG_UPDATE_CURRENT`), jadi tidak perlu membatalkan manual sebelum menjadwal ulang.
     *
     * @param context Context apa pun; hanya `applicationContext` yang dipakai.
     * @param hour Jam pengingat, format 24 jam (0..23).
     * @param minute Menit pengingat (0..59).
     * @return `true` bila alarm berhasil dipasang.
     */
    fun scheduleDailyReminder(context: Context, hour: Int, minute: Int): Boolean {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: run {
            Timber.e("AlarmManager tidak tersedia — pengingat tidak dijadwalkan")
            return false
        }

        val pendingIntent = reminderPendingIntent(appContext)
        val triggerAtMillis = nextTriggerTimeMillis(hour, minute)

        if (canScheduleExactAlarms(appContext)) {
            // PRESISI — menembus Doze, tapi hanya berbunyi SEKALI.
            // Pengulangan hariannya diurus ReminderAlarmReceiver yang memanggil
            // scheduleDailyReminder() lagi setiap kali alarm terpicu.
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,     // RTC_WAKEUP: pakai jam dinding & bangunkan perangkat
                triggerAtMillis,
                pendingIntent
            )
            Timber.d("Pengingat presisi dijadwalkan: %s", triggerAtMillis.toReadableTime())
        } else {
            // HEMAT BATERAI — berulang otomatis tiap 24 jam, tapi waktunya bisa digeser
            // sistem beberapa menit dan tertunda selama Doze.
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
            Timber.d("Pengingat berulang (inexact) dijadwalkan: %s", triggerAtMillis.toReadableTime())
        }
        return true
    }

    /**
     * Membatalkan pengingat harian yang sedang terpasang.
     *
     * [PendingIntent] dibuat ulang dengan **request code & Intent yang sama persis** supaya
     * sistem mengenalinya sebagai alarm yang sama; tanpa itu, `cancel()` tidak menemukan
     * apa pun dan alarm tetap berbunyi. Setelah alarmnya dibatalkan, PendingIntent-nya
     * sendiri ikut dibuang agar tidak menyisakan token di sistem.
     *
     * @param context Context apa pun; hanya `applicationContext` yang dipakai.
     */
    fun cancelReminder(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: return

        val pendingIntent = reminderPendingIntent(appContext)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()

        Timber.d("Pengingat harian dibatalkan")
    }

    /**
     * Menjadwalkan ulang pengingat dari [PreferenceManager] — **hanya** bila pengguna
     * memang mengaktifkannya.
     *
     * Dipanggil dari:
     * - [com.smartai.assistant.receiver.BootReceiver] setelah perangkat menyala ulang
     *   (alarm hilang saat perangkat mati), dan
     * - [ReminderAlarmReceiver] untuk memasang jadwal hari berikutnya pada mode presisi.
     *
     * @return `true` bila alarm dipasang; `false` bila pengingat sedang nonaktif.
     */
    fun rescheduleIfEnabled(context: Context): Boolean {
        val prefs = PreferenceManager.getInstance(context)
        if (!prefs.isReminderEnabled()) {
            Timber.d("Pengingat nonaktif — tidak ada yang dijadwalkan ulang")
            return false
        }
        val (hour, minute) = prefs.getReminderTime()
        return scheduleDailyReminder(context, hour, minute)
    }

    /**
     * Mengecek apakah aplikasi boleh memasang alarm presisi.
     *
     * Sejak Android 12 (API 31) `setExact*` membutuhkan izin `SCHEDULE_EXACT_ALARM` yang
     * bisa dicabut pengguna kapan saja lewat Settings — jadi statusnya harus dicek setiap
     * kali menjadwalkan, bukan sekali di awal. Memanggil `setExactAndAllowWhileIdle` tanpa
     * izin ini melempar `SecurityException`.
     *
     * Di bawah API 31, alarm presisi selalu diizinkan.
     */
    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    /**
     * Membuat [PendingIntent] menuju [ReminderAlarmReceiver].
     *
     * `FLAG_IMMUTABLE` menandakan Intent di dalamnya tidak boleh diubah penerima —
     * wajib sejak Android 12 (API 31) untuk PendingIntent yang tidak perlu dimodifikasi,
     * dan memang praktik yang benar: aplikasi lain tidak boleh mengarahkan ulang alarm kita.
     *
     * `FLAG_UPDATE_CURRENT` membuat penjadwalan ulang menimpa alarm lama alih-alih
     * membuat alarm kedua.
     */
    private fun reminderPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            action = ReminderAlarmReceiver.ACTION_DAILY_REMINDER
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DAILY_REMINDER,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    /**
     * Menghitung kapan alarm harus berbunyi berikutnya.
     *
     * Bila jam yang dipilih **hari ini sudah lewat**, jadwal dimajukan ke besok —
     * tanpa ini, alarm dengan waktu di masa lalu akan langsung berbunyi saat dipasang.
     *
     * @return Unix epoch milliseconds waktu pemicu berikutnya.
     */
    private fun nextTriggerTimeMillis(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val trigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (trigger.timeInMillis <= now.timeInMillis) {
            trigger.add(Calendar.DAY_OF_YEAR, 1)   // waktunya sudah lewat → besok
        }
        return trigger.timeInMillis
    }

    /** Format waktu untuk log agar mudah dibaca saat verifikasi di Logcat. */
    private fun Long.toReadableTime(): String =
        java.text.SimpleDateFormat("dd MMM yyyy HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date(this))
}
