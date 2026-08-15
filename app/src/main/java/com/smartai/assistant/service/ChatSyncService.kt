package com.smartai.assistant.service

import android.Manifest
import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.smartai.assistant.R
import com.smartai.assistant.SmartAiApplication
import com.smartai.assistant.data.remote.ApiResult
import com.smartai.assistant.data.repository.ChatRepository
import com.smartai.assistant.receiver.SyncCompleteReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean

/**
 * **Foreground Started Service** yang mengunggah riwayat chat yang belum tersinkron
 * ke server, lalu menyiarkan [SyncCompleteReceiver.ACTION_SYNC_COMPLETE] setelah selesai.
 *
 * ## Started Service vs Bound Service
 *
 * | Aspek           | Started Service (dipakai di sini)                  | Bound Service                                   |
 * |-----------------|----------------------------------------------------|-------------------------------------------------|
 * | Cara memulai    | `startService()` / `startForegroundService()`       | `bindService()`                                  |
 * | Umur            | hidup sampai `stopSelf()`/`stopService()` dipanggil  | mati begitu **semua** client melepas ikatan      |
 * | Komunikasi      | satu arah lewat `Intent` (fire-and-forget)          | dua arah lewat [IBinder] (client memanggil method)|
 * | [onBind]        | mengembalikan `null`                                | mengembalikan [IBinder] milik service            |
 * | Cocok untuk     | pekerjaan sekali jalan yang harus selesai           | client yang butuh query/kontrol terus-menerus    |
 *
 * **Kenapa unbound Started Service untuk kasus ini:** sinkronisasi adalah pekerjaan
 * "tembak lalu lupakan" — pengguna menekan "Sinkronkan Sekarang" lalu boleh langsung
 * menutup layar Settings. Kalau memakai Bound Service, service akan **ikut mati** saat
 * Activity terakhir melepas ikatannya, sehingga sinkronisasi terpotong di tengah jalan.
 * UI juga tidak perlu memanggil method apa pun di dalam service; hasilnya cukup
 * dikabarkan sekali lewat broadcast — jadi [IBinder] tidak diperlukan dan [onBind]
 * mengembalikan `null`.
 *
 * ## Kenapa Foreground Service
 * Sejak Android 8.0 (API 26) service background biasa dihentikan sistem beberapa saat
 * setelah aplikasi tidak terlihat. Foreground Service — ditandai notifikasi persisten
 * yang tidak bisa di-swipe — memberi tahu pengguna bahwa ada pekerjaan berjalan dan
 * membuat sistem tidak sembarangan mematikannya di tengah unggahan.
 *
 * ## Threading
 * **Service berjalan di main thread**, sama seperti Activity — tidak otomatis membuat
 * thread sendiri. Karena itu seluruh pekerjaan dijalankan di [serviceScope]
 * (`Dispatchers.IO`), dan scope-nya dibatalkan di [onDestroy] agar tidak ada coroutine
 * yang menggantung setelah service mati.
 *
 * ## Cara memulai
 * ```kotlin
 * // dari Activity yang sedang terlihat (lihat SettingsActivity)
 * ContextCompat.startForegroundService(context, ChatSyncService.newIntent(context))
 * ```
 */
class ChatSyncService : Service() {

    companion object {
        /** ID channel notifikasi untuk semua notifikasi sinkronisasi. */
        const val CHANNEL_ID = "sync_channel"

        /** ID notifikasi foreground; konstan agar pembaruan progres menimpa notifikasi yang sama. */
        private const val NOTIFICATION_ID = 1001

        /** Intent eksplisit untuk memulai service ini. */
        fun newIntent(context: Context): Intent = Intent(context, ChatSyncService::class.java)
    }

    /**
     * Scope coroutine milik service.
     *
     * [SupervisorJob] dipakai supaya satu coroutine yang gagal tidak ikut membatalkan
     * coroutine lain dalam scope yang sama.
     */
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Penjaga agar penekanan tombol berkali-kali tidak menjalankan sinkronisasi ganda.
     *
     * [onStartCommand] bisa terpanggil berulang pada instance service yang **sama**
     * selama service masih hidup.
     */
    private val isSyncing = AtomicBoolean(false)

    /**
     * `startId` dari permintaan start terakhir.
     *
     * [stopSelf] harus dipanggil dengan id **terbaru**: memakai id lama membuat sistem
     * menolak menghentikan service (karena menganggap masih ada permintaan yang belum
     * ditangani), sehingga notifikasi foreground tertinggal di status bar selamanya.
     */
    @Volatile
    private var lastStartId: Int = 0

    private val repository: ChatRepository
        get() = (application as SmartAiApplication).container.repository

    private val notificationManager by lazy { NotificationManagerCompat.from(this) }

    // ════════════════════════════════════════════════════════════════════════
    // 1. onCreate() — sekali seumur hidup instance service
    // ════════════════════════════════════════════════════════════════════════
    /** Menyiapkan notification channel sebelum notifikasi pertama ditampilkan. */
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        Timber.d("ChatSyncService#onCreate — thread=%s", Thread.currentThread().name)
    }

    // ════════════════════════════════════════════════════════════════════════
    // 2. onStartCommand() — dipanggil setiap kali startService() dieksekusi
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Berjalan di **main thread**. Karena itu isinya hanya: naik ke foreground,
     * lalu melempar pekerjaan sesungguhnya ke [serviceScope].
     *
     * Sistem memberi tenggat ~5 detik setelah `startForegroundService()` untuk memanggil
     * `startForeground()`; kalau lewat, aplikasi crash dengan
     * `ForegroundServiceDidNotStartInTimeException`. Jadi [startForegroundWithNotification]
     * dipanggil paling awal, sebelum kerja apa pun.
     *
     * @return [START_NOT_STICKY] — bila sistem terpaksa mematikan service ini karena
     *   kehabisan memori, jangan hidupkan ulang otomatis dengan Intent kosong.
     *   Sinkronisasi adalah aksi yang dipicu pengguna; mengulanginya diam-diam di
     *   latar belakang bukan yang diharapkan. Pesan yang belum terkirim tetap
     *   `is_synced = 0` dan ikut pada sinkronisasi berikutnya.
     */
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("ChatSyncService#onStartCommand startId=%d, thread=%s", startId, Thread.currentThread().name)
        lastStartId = startId

        // WAJIB duluan — tenggat 5 detik dari sistem.
        startForegroundWithNotification(getString(R.string.sync_notification_text))

        // Sudah ada sinkronisasi berjalan? Abaikan permintaan baru.
        if (!isSyncing.compareAndSet(false, true)) {
            Timber.d("Sinkronisasi sedang berjalan — permintaan startId=%d diabaikan", startId)
            return START_NOT_STICKY
        }

        serviceScope.launch {
            Timber.d("Sinkronisasi mulai — thread=%s (harus BUKAN main)", Thread.currentThread().name)

            // try/finally: apa pun yang terjadi (error tak terduga, scope dibatalkan),
            // service wajib turun dari foreground — kalau tidak, notifikasi persisten
            // tertinggal di status bar dan service terus hidup.
            try {
                val result = repository.syncPendingMessages { current, total ->
                    // Progres dari repository → perbarui teks notifikasi yang sama.
                    updateNotification(getString(R.string.sync_notification_progress, current, total))
                }

                val syncedCount = when (result) {
                    is ApiResult.Success -> result.data
                    is ApiResult.Error -> {
                        Timber.w("Sinkronisasi gagal: %s", result.message)
                        0
                    }
                }

                // 3. Kabarkan hasilnya lewat broadcast kustom (materi BroadcastReceiver).
                //    Penerimanya: SyncCompleteReceiver yang terdaftar dinamis di SettingsActivity.
                sendBroadcast(SyncCompleteReceiver.newIntent(this@ChatSyncService, syncedCount))
                Timber.d("Broadcast %s dikirim (%d pesan)", SyncCompleteReceiver.ACTION_SYNC_COMPLETE, syncedCount)
            } finally {
                isSyncing.set(false)
                stopSyncService()
            }
        }

        return START_NOT_STICKY
    }

    // ════════════════════════════════════════════════════════════════════════
    // 3. onBind() — unbound service
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Mengembalikan `null` karena ini **Started Service**, bukan Bound Service:
     * tidak ada client yang perlu memanggil method di dalam service ini.
     * Hasil pekerjaan dikabarkan lewat broadcast, bukan lewat [IBinder].
     */
    override fun onBind(intent: Intent?): IBinder? = null

    // ════════════════════════════════════════════════════════════════════════
    // 4. onDestroy() — bersihkan resource
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Membatalkan [serviceScope]. Tanpa ini, coroutine yang masih berjalan akan terus
     * hidup setelah service mati dan menahan referensi ke Service (memory leak).
     */
    override fun onDestroy() {
        serviceScope.cancel()
        Timber.d("ChatSyncService#onDestroy — scope dibatalkan")
        super.onDestroy()
    }

    // ════════════════════════════════════════════════════════════════════════
    // Notifikasi
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Membuat notification channel `sync_channel`.
     *
     * Channel wajib ada sejak Android 8.0 (API 26) — tanpa channel, notifikasi tidak
     * pernah muncul. [NotificationChannelCompat] menangani perbedaan versi, jadi tidak
     * perlu pengecekan `Build.VERSION` manual. Membuat channel yang sudah ada bersifat
     * no-op, aman dipanggil berulang.
     *
     * `IMPORTANCE_LOW` dipilih agar notifikasi tidak berbunyi/bergetar — ini notifikasi
     * status, bukan sesuatu yang menuntut perhatian pengguna.
     */
    private fun createNotificationChannel() {
        val channel = NotificationChannelCompat.Builder(
            CHANNEL_ID,
            NotificationManagerCompat.IMPORTANCE_LOW
        )
            .setName(getString(R.string.sync_channel_name))
            .setDescription(getString(R.string.sync_channel_description))
            .setShowBadge(false)
            .build()

        notificationManager.createNotificationChannel(channel)
    }

    /**
     * Membangun notifikasi persisten untuk foreground state.
     *
     * @param contentText Teks status yang ditampilkan; berubah mengikuti progres.
     */
    private fun buildNotification(contentText: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_cloud_download)
            .setContentTitle(getString(R.string.sync_notification_title))
            .setContentText(contentText)
            .setOngoing(true)               // tidak bisa di-swipe selama service foreground
            .setOnlyAlertOnce(true)         // pembaruan progres tidak memicu alert berulang
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    /**
     * Menaikkan service ke **foreground state**.
     *
     * [ServiceCompat.startForeground] dipakai agar tipe layanan `dataSync` ikut
     * dikirimkan pada Android 10+ (API 29) — sejak Android 14 (API 34) tipe ini
     * **wajib** cocok dengan `android:foregroundServiceType` di Manifest, kalau tidak
     * sistem melempar `MissingForegroundServiceTypeException`.
     *
     * Catatan Android 13+: notifikasinya sendiri baru terlihat jika izin
     * `POST_NOTIFICATIONS` sudah diberikan (diminta di SettingsActivity). Tanpa izin itu
     * service tetap berjalan sebagai foreground, hanya notifikasinya yang tidak tampil.
     */
    private fun startForegroundWithNotification(contentText: String) {
        // Tipe foreground service baru ada sejak API 29; di bawah itu kirim 0 (tanpa tipe),
        // karena konsep foregroundServiceType memang belum dikenal sistemnya.
        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            0
        }

        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(contentText),
            serviceType
        )
    }

    /**
     * Memperbarui teks notifikasi yang sedang tampil (ID-nya sama, jadi menimpa).
     *
     * Izin POST_NOTIFICATIONS (Android 13+) dicek ulang di sini karena bisa dicabut
     * pengguna kapan saja — service tetap berjalan, hanya notifikasinya yang dilewati.
     */
    private fun updateNotification(contentText: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!notificationManager.areNotificationsEnabled()) return

        notificationManager.notify(NOTIFICATION_ID, buildNotification(contentText))
    }

    /**
     * Menutup foreground state, menghapus notifikasi, lalu menghentikan service.
     *
     * `STOP_FOREGROUND_REMOVE` menghapus notifikasi bersamaan dengan turunnya service
     * dari foreground. [stopSelf] memakai [lastStartId] — permintaan start yang datang
     * saat sinkronisasi berjalan sengaja diabaikan, jadi tidak ada pekerjaan tertunda
     * yang perlu dilindungi oleh id lama.
     */
    private fun stopSyncService() {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf(lastStartId)
        Timber.d("ChatSyncService dihentikan (startId=%d)", lastStartId)
    }
}
