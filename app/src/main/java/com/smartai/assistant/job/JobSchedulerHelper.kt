package com.smartai.assistant.job

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * Titik masuk penjadwalan [BackupJobService] lewat [JobScheduler].
 *
 * ## Kenapa JobScheduler, bukan AlarmManager
 * [android.app.AlarmManager] menjalankan sesuatu **pada waktu tertentu** tanpa peduli
 * kondisi perangkat — cocok untuk pengingat (lihat
 * [com.smartai.assistant.alarm.AlarmScheduler]). [JobScheduler] menjalankan sesuatu
 * **saat kondisinya tepat**: sistem menunggu sampai semua constraint terpenuhi, lalu
 * menggabungkan pekerjaan beberapa aplikasi sekaligus agar perangkat cukup bangun sekali.
 * Untuk backup — yang tidak mendesak tapi berat — pendekatan kedua jauh lebih hemat.
 *
 * ## Constraint yang dipakai & alasannya
 * ```
 * setRequiresDeviceIdle(true)                        → tidak mengganggu pemakaian
 * setRequiresCharging(true)                          → tidak menghabiskan baterai
 * setRequiredNetworkType(NETWORK_TYPE_UNMETERED)     → tidak memakan kuota seluler
 * setPeriodic(24 jam)                                → cukup sekali sehari
 * setPersisted(true)                                 → tetap terjadwal setelah reboot
 * ```
 * Konsekuensinya: **waktu eksekusi tidak bisa dipastikan**. Job baru berjalan ketika
 * ketiga kondisi terpenuhi bersamaan (biasanya malam hari saat perangkat dicas dan
 * terhubung WiFi) — dan itu memang yang diinginkan untuk transfer data yang efisien.
 *
 * Catatan: [JobInfo.Builder.setBackoffCriteria] sengaja **tidak** dipakai karena
 * `JobInfo` menolak kombinasi backoff + `setRequiresDeviceIdle` saat `build()`.
 */
object JobSchedulerHelper {

    /**
     * ID job backup — harus **konstan** dan unik di dalam aplikasi.
     *
     * Menjadwalkan job dengan ID yang sama akan **menimpa** jadwal lama, bukan membuat
     * job kedua; ID ini pula yang dipakai [cancelBackupJob] untuk menemukan job tersebut.
     */
    const val JOB_ID_BACKUP = 3001

    /** Interval backup: sekali sehari. */
    private val BACKUP_INTERVAL_MS = TimeUnit.HOURS.toMillis(24)

    /**
     * Menjadwalkan backup periodik.
     *
     * @param context Context apa pun; hanya `applicationContext` yang dipakai.
     * @return `true` bila [JobScheduler] menerima jadwalnya.
     */
    fun scheduleBackupJob(context: Context): Boolean {
        val appContext = context.applicationContext
        val jobScheduler = appContext.getSystemService(JobScheduler::class.java) ?: run {
            Timber.e("JobScheduler tidak tersedia — backup tidak dijadwalkan")
            return false
        }

        // ComponentName menunjuk kelas service yang akan dijalankan sistem.
        // Service-nya WAJIB terdaftar di Manifest dengan permission BIND_JOB_SERVICE,
        // kalau tidak schedule() melempar IllegalArgumentException.
        val componentName = ComponentName(appContext, BackupJobService::class.java)

        val jobInfo = JobInfo.Builder(JOB_ID_BACKUP, componentName)
            // Hanya saat perangkat menganggur — I/O berat tidak mengganggu aplikasi
            // yang sedang dipakai pengguna.
            .setRequiresDeviceIdle(true)
            // Hanya saat mengisi daya — backup tidak memotong sisa baterai pengguna.
            .setRequiresCharging(true)
            // Hanya lewat jaringan tidak berbayar-per-byte (WiFi) — melindungi kuota
            // data seluler, inti dari "efficient data transfer".
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_UNMETERED)
            // Periodik 24 jam. Sistem menentukan momen persisnya di dalam tiap periode.
            .setPeriodic(BACKUP_INTERVAL_MS)
            // Bertahan melewati reboot. Butuh permission RECEIVE_BOOT_COMPLETED
            // (sudah dideklarasikan di Manifest untuk BootReceiver).
            .setPersisted(true)
            .build()

        val result = jobScheduler.schedule(jobInfo)
        val success = result == JobScheduler.RESULT_SUCCESS

        if (success) {
            Timber.d("Backup job dijadwalkan (id=%d, tiap %d jam)", JOB_ID_BACKUP, TimeUnit.MILLISECONDS.toHours(BACKUP_INTERVAL_MS))
        } else {
            Timber.e("JobScheduler menolak jadwal backup (result=%d)", result)
        }
        return success
    }

    /**
     * Membatalkan job backup yang terjadwal. Aman dipanggil meski tidak ada job aktif.
     *
     * @param context Context apa pun; hanya `applicationContext` yang dipakai.
     */
    fun cancelBackupJob(context: Context) {
        val jobScheduler = context.applicationContext
            .getSystemService(JobScheduler::class.java) ?: return

        jobScheduler.cancel(JOB_ID_BACKUP)
        Timber.d("Backup job dibatalkan (id=%d)", JOB_ID_BACKUP)
    }

    /**
     * Mengecek apakah job backup sedang terjadwal.
     *
     * Dipakai [com.smartai.assistant.ui.settings.SettingsActivity] untuk memulihkan
     * posisi switch — [JobScheduler] sudah menyimpan status ini sendiri, jadi tidak
     * perlu duplikasi di SharedPreferences.
     */
    fun isBackupScheduled(context: Context): Boolean {
        val jobScheduler = context.applicationContext
            .getSystemService(JobScheduler::class.java) ?: return false

        return jobScheduler.getPendingJob(JOB_ID_BACKUP) != null
    }
}
