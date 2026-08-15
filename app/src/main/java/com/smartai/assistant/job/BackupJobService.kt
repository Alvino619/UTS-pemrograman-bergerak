package com.smartai.assistant.job

import android.app.job.JobParameters
import android.app.job.JobService
import android.content.Context
import com.smartai.assistant.data.local.AppDatabase
import com.smartai.assistant.data.local.DatabaseHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.coroutines.coroutineContext

/**
 * [JobService] yang mem-backup seluruh database aplikasi menjadi satu file **zip**.
 *
 * Dijalankan [android.app.job.JobScheduler] hanya ketika kondisi perangkat menguntungkan —
 * lihat constraint di [JobSchedulerHelper.scheduleBackupJob].
 *
 * ## Kenapa constraint itu inti dari "efficient data transfer"
 * | Constraint                | Yang dicegah                                                                 |
 * |---------------------------|------------------------------------------------------------------------------|
 * | `setRequiredNetworkType(UNMETERED)` | Backup berukuran besar menghabiskan **kuota data seluler** pengguna. WiFi tidak berbayar per-byte, jadi transfer besar dipindahkan ke sana. |
 * | `setRequiresCharging(true)` | Menulis file besar + upload menguras **baterai**. Saat mengisi daya, biayanya nol bagi pengguna. |
 * | `setRequiresDeviceIdle(true)` | I/O berat bersaing dengan aplikasi yang sedang dipakai dan membuat UI tersendat. Saat idle, tidak ada yang terganggu. |
 *
 * Ditambah **kompresi zip** sebelum transfer: file SQLite berisi banyak ruang kosong dan
 * teks berulang, sehingga zip biasanya memangkas ukurannya secara signifikan — makin kecil
 * data, makin sedikit kuota, waktu, dan baterai yang terpakai saat diunggah.
 *
 * ## JobService berjalan di MAIN THREAD
 * Berbeda dari namanya, [onStartJob] dipanggil di main thread. Karena itu seluruh kerja
 * dilempar ke [jobScope] (`Dispatchers.IO`) dan [onStartJob] mengembalikan `true` untuk
 * memberi tahu sistem "pekerjaan masih berjalan, jangan anggap selesai" — sistem baru
 * melepaskan wakelock job setelah [jobFinished] dipanggil.
 *
 * ## Perbandingan singkat dengan WorkManager
 * WorkManager adalah pembungkus modern yang memakai JobScheduler di baliknya (API 23+)
 * dan menambahkan antrean persisten, chaining, serta backoff otomatis. JobScheduler
 * dipakai langsung di sini karena materi ini memang tentang API dasarnya; untuk aplikasi
 * baru, `PeriodicWorkRequestBuilder<BackupWorker>(24, TimeUnit.HOURS)` dengan
 * `Constraints` yang setara adalah pilihan yang lebih ringkas.
 */
class BackupJobService : JobService() {

    companion object {
        /** Nama folder backup di internal storage aplikasi. */
        private const val BACKUP_DIR_NAME = "backups"

        /** Jumlah file backup terbaru yang dipertahankan; sisanya dihapus. */
        private const val MAX_BACKUP_FILES = 5

        private const val BUFFER_SIZE = 8 * 1024
    }

    /** Scope milik service; dibatalkan di [onDestroy] agar tidak ada kerja yang menggantung. */
    private val jobScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Referensi ke pekerjaan yang sedang berjalan, supaya [onStopJob] bisa membatalkannya. */
    private var backupJob: Job? = null

    // ════════════════════════════════════════════════════════════════════════
    // onStartJob() — MAIN THREAD; sistem menganggap job mulai berjalan
    // ════════════════════════════════════════════════════════════════════════
    /**
     * @return `true` — pekerjaan dijalankan **asinkron**, jadi sistem harus menunggu
     *   [jobFinished] dipanggil. Mengembalikan `false` berarti "pekerjaan sudah selesai
     *   saat method ini kembali", dan coroutine yang baru dimulai akan dimatikan sistem.
     */
    override fun onStartJob(params: JobParameters?): Boolean {
        val jobParams = params ?: return false
        Timber.d("BackupJobService#onStartJob id=%d, thread=%s", jobParams.jobId, Thread.currentThread().name)

        backupJob = jobScope.launch {
            val result = runCatching { performBackup(applicationContext) }

            result
                .onSuccess { file ->
                    Timber.d("Backup selesai: %s (%d KB)", file.name, file.length() / 1024)
                }
                .onFailure { e ->
                    Timber.e(e, "Backup gagal")
                }

            // WAJIB dipanggil, apa pun hasilnya — tanpa ini sistem menahan wakelock
            // dan menganggap job masih berjalan sampai batas waktunya habis.
            // `wantsReschedule = false`: ini job periodik, jadwal berikutnya sudah otomatis.
            jobFinished(jobParams, false)
        }
        return true
    }

    // ════════════════════════════════════════════════════════════════════════
    // onStopJob() — sistem mencabut job di tengah jalan
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Dipanggil ketika constraint tidak lagi terpenuhi (charger dicabut, WiFi putus,
     * perangkat dipakai lagi) atau sistem butuh sumber daya.
     *
     * @return `true` agar job **dijadwalkan ulang** — backup yang terpotong tidak berguna,
     *   jadi lebih baik diulang saat kondisi perangkat kembali mendukung.
     */
    override fun onStopJob(params: JobParameters?): Boolean {
        Timber.w("BackupJobService#onStopJob — job dihentikan sistem, akan dijadwalkan ulang")
        backupJob?.cancel()
        backupJob = null
        return true
    }

    override fun onDestroy() {
        jobScope.cancel()
        super.onDestroy()
    }

    // ════════════════════════════════════════════════════════════════════════
    // Proses backup
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Menyalin seluruh file database ke satu arsip zip di
     * `filesDir/backups/smartai-backup-<timestamp>.zip`.
     *
     * Dua database ikut dibackup:
     * - `smartai_db` — Room ([AppDatabase]), berisi riwayat chat.
     * - `smartaiassistant.db` — SQLite native ([DatabaseHelper]), berisi tabel `item`.
     *
     * Penyimpanan lokal dipakai karena project ini belum punya endpoint backup. Untuk
     * mengunggahnya, tinggal kirim file zip hasil fungsi ini lewat Retrofit
     * (`@Multipart` + `MultipartBody.Part`) — constraint job di atas justru dirancang
     * untuk skenario upload itu.
     *
     * @return file zip hasil backup.
     */
    private suspend fun performBackup(context: Context): File {
        // Room memakai mode WAL: sebagian transaksi masih berada di file `-wal` dan belum
        // dipindahkan ke file utama. Checkpoint memaksa penggabungan itu lebih dulu supaya
        // isi backup benar-benar mutakhir, bukan potret setengah jadi.
        checkpointRoomDatabase(context)
        coroutineContext.ensureActive()

        val sourceFiles = databaseFiles(context)
        require(sourceFiles.isNotEmpty()) { "Tidak ada file database yang bisa dibackup" }

        val backupDir = File(context.filesDir, BACKUP_DIR_NAME).apply { mkdirs() }
        val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val backupFile = File(backupDir, "smartai-backup-$timestamp.zip")

        val totalSourceSize = sourceFiles.sumOf { it.length() }

        // KOMPRESI — memperkecil data sebelum disimpan/ditransfer.
        ZipOutputStream(backupFile.outputStream().buffered()).use { zip ->
            sourceFiles.forEach { file ->
                // Dicek tiap file supaya onStopJob() benar-benar bisa menghentikan proses
                // di tengah jalan, bukan menunggu semua file selesai.
                coroutineContext.ensureActive()

                zip.putNextEntry(ZipEntry(file.name))
                file.inputStream().buffered().use { input ->
                    input.copyTo(zip, BUFFER_SIZE)
                }
                zip.closeEntry()
                Timber.d("Ditambahkan ke arsip: %s (%d KB)", file.name, file.length() / 1024)
            }
        }

        Timber.d(
            "Kompresi: %d KB → %d KB (hemat %d%%)",
            totalSourceSize / 1024,
            backupFile.length() / 1024,
            if (totalSourceSize > 0) 100 - (backupFile.length() * 100 / totalSourceSize) else 0
        )

        pruneOldBackups(backupDir)
        return backupFile
    }

    /**
     * Menjalankan `PRAGMA wal_checkpoint(FULL)` pada database Room.
     *
     * Tanpa ini, transaksi terakhir bisa saja hanya ada di file `-wal` dan tidak ikut
     * tersalin dengan utuh.
     */
    private fun checkpointRoomDatabase(context: Context) {
        runCatching {
            AppDatabase.getInstance(context).openHelper.writableDatabase
                .query("PRAGMA wal_checkpoint(FULL)")
                .use { it.moveToFirst() }
        }.onFailure { Timber.w(it, "Checkpoint WAL gagal — backup tetap dilanjutkan") }
    }

    /**
     * Mengumpulkan file database yang ada, termasuk file pendamping `-wal` dan `-shm`
     * milik mode WAL (keduanya bagian sah dari satu database SQLite).
     */
    private fun databaseFiles(context: Context): List<File> =
        listOf(AppDatabase.DATABASE_NAME, DatabaseHelper.DATABASE_NAME)
            .flatMap { name ->
                val main = context.getDatabasePath(name)
                listOf(main, File("${main.path}-wal"), File("${main.path}-shm"))
            }
            .filter { it.exists() && it.length() > 0 }

    /**
     * Menyisakan [MAX_BACKUP_FILES] arsip terbaru.
     *
     * Job periodik berjalan tiap 24 jam; tanpa pembersihan, folder backup tumbuh tanpa
     * batas dan justru memakan storage pengguna — kebalikan dari tujuan efisiensi.
     */
    private fun pruneOldBackups(backupDir: File) {
        val backups = backupDir.listFiles { file -> file.extension == "zip" }
            ?.sortedByDescending { it.lastModified() }
            ?: return

        backups.drop(MAX_BACKUP_FILES).forEach { old ->
            if (old.delete()) Timber.d("Backup lama dihapus: %s", old.name)
        }
    }
}
