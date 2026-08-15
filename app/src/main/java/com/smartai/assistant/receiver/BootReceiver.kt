package com.smartai.assistant.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.smartai.assistant.alarm.AlarmScheduler
import com.smartai.assistant.data.local.PreferenceManager
import com.smartai.assistant.job.JobSchedulerHelper
import timber.log.Timber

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
 *   membutuhkan kode yang sedang hidup — tidak mungkin terpenuhi di titik ini.
 * - Registrasi statis membuat sistem **membangunkan** aplikasi khusus untuk menyampaikan
 *   broadcast tersebut.
 * - `BOOT_COMPLETED` adalah salah satu broadcast yang **dikecualikan** dari larangan
 *   broadcast implisit Android 8.0, justru karena kebutuhan seperti ini.
 *
 * Syarat tambahan:
 * 1. Permission `android.permission.RECEIVE_BOOT_COMPLETED` di Manifest.
 * 2. `android:exported="true"` pada `<receiver>` — pengirimnya adalah sistem, proses lain.
 * 3. Pengguna harus pernah membuka aplikasi minimal sekali sejak install; app yang berada
 *    dalam *stopped state* tidak menerima broadcast apa pun.
 *
 * ## Batas waktu eksekusi
 * [onReceive] berjalan di main thread dan hanya boleh berlangsung singkat (~10 detik
 * sebelum ANR). Menjadwalkan ulang alarm adalah operasi ringan sehingga aman dilakukan
 * langsung di sini; kalau butuh kerja berat, pakai `WorkManager` atau Service.
 */
class BootReceiver : BroadcastReceiver() {

    /**
     * Dipanggil sistem setelah perangkat selesai boot.
     *
     * Action tetap divalidasi — receiver statis bisa saja menerima Intent lain jika
     * IntentFilter-nya diperluas di kemudian hari.
     */
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) {
            Timber.d("BootReceiver mengabaikan action tak dikenal: %s", intent?.action)
            return
        }
        val ctx = context ?: return

        Timber.i(
            "BOOT_COMPLETED diterima — menjadwalkan ulang pengingat (package=%s)",
            ctx.packageName
        )

        // 1. Alarm dihapus sistem saat perangkat mati — pasang ulang dari preferensi
        //    tersimpan. Tidak melakukan apa pun bila pengguna memang menonaktifkan pengingat.
        val rescheduled = AlarmScheduler.rescheduleIfEnabled(ctx)
        Timber.d("Penjadwalan ulang pengingat setelah boot: %s", rescheduled)

        // 2. Job backup dibuat dengan setPersisted(true) sehingga JobScheduler seharusnya
        //    memulihkannya sendiri. Pengecekan ini sekadar jaring pengaman: kalau ternyata
        //    job hilang (mis. aplikasi pernah di-force stop), jadwalnya dipasang lagi
        //    sesuai preferensi pengguna.
        val prefs = PreferenceManager.getInstance(ctx)
        if (prefs.isAutoBackupEnabled() && !JobSchedulerHelper.isBackupScheduled(ctx)) {
            JobSchedulerHelper.scheduleBackupJob(ctx)
            Timber.d("Job backup dijadwalkan ulang setelah boot")
        }
    }
}
