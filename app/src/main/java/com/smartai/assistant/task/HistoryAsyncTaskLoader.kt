package com.smartai.assistant.task

import android.content.Context
import android.os.SystemClock
import androidx.loader.content.AsyncTaskLoader
import com.smartai.assistant.data.local.AppDatabase
import com.smartai.assistant.data.local.entity.ChatEntity
import timber.log.Timber

/**
 * Memuat seluruh riwayat chat memakai **[AsyncTaskLoader]** — alternatif "yang lebih
 * modern" dari [LoadHistoryAsyncTask] pada era sebelum Coroutine/ViewModel.
 *
 * ## Kelebihan dibanding AsyncTask murni
 * | Aspek                | AsyncTask                          | AsyncTaskLoader                              |
 * |----------------------|------------------------------------|----------------------------------------------|
 * | Rotasi layar         | task ikut mati / hasil dibuang     | dikelola [androidx.loader.app.LoaderManager], hasil dikirim ulang |
 * | Cache hasil          | tidak ada                          | ada ([cachedData] + [deliverResult])         |
 * | Cancel               | manual `cancel(true)`              | otomatis saat Loader di-stop/reset           |
 * | Referensi Context    | rawan bocor ke Activity            | `Loader` menyimpan **applicationContext**    |
 *
 * ## Kenapa keduanya tetap ditinggalkan pada pengembangan modern
 * LoaderManager di-deprecate bersama AsyncTask di API 30. API-nya bertele-tele
 * (harus mengurus `onStartLoading`/`onStopLoading`/`onReset` sendiri), tidak punya
 * jalur pelaporan error yang jelas, dan tidak reaktif — data tidak otomatis diperbarui
 * saat isi tabel berubah. Padanan modernnya jauh lebih ringkas:
 * ```kotlin
 * // Room Flow + ViewModel: lifecycle-aware, otomatis update saat data berubah
 * val history = chatDao.getAllChats()
 *     .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
 * ```
 * Kelas ini tetap didemonstrasikan untuk **pemenuhan materi background task klasik**.
 *
 * ## Urutan pemanggilan lifecycle Loader
 * ```
 * LoaderManager.initLoader(id, args, callbacks)
 *    └─> onCreateLoader()   (di HistoryActivity) ← MAIN thread : Loader dibuat
 *         └─> onStartLoading()   ← MAIN thread   : cek cache, kalau kosong forceLoad()
 *              └─> loadInBackground()  ← WORKER thread : query database (blocking)
 *                   └─> deliverResult() ← MAIN thread : simpan cache lalu teruskan
 *                        └─> onLoadFinished() (di HistoryActivity) ← MAIN thread
 * Activity dihancurkan permanen:
 *    └─> onStopLoading() ─> onReset() ─> onLoaderReset() (di HistoryActivity)
 * ```
 *
 * @param context Context pemanggil. [androidx.loader.content.Loader] otomatis menyimpan
 *   `context.applicationContext`, jadi Activity tidak ikut tertahan di memori.
 */
class HistoryAsyncTaskLoader(context: Context) : AsyncTaskLoader<List<ChatEntity>>(context) {

    companion object {
        /** Jeda simulasi kerja berat (ms) agar ProgressBar sempat terlihat saat demo. */
        private const val SIMULATED_WORK_MS = 700L
    }

    /**
     * Hasil query terakhir.
     *
     * Inilah nilai tambah utama Loader: setelah rotasi layar, [onStartLoading] bisa
     * langsung mengirim ulang data ini tanpa menyentuh database lagi.
     */
    private var cachedData: List<ChatEntity>? = null

    // ════════════════════════════════════════════════════════════════════════
    // 1. onStartLoading() — MAIN THREAD, dipanggil saat Loader mulai/di-restart
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Berjalan di **main thread** setiap kali Loader di-start (termasuk saat Activity
     * kembali ke foreground).
     *
     * `AsyncTaskLoader` **tidak** memuat data dengan sendirinya — [forceLoad] harus
     * dipanggil eksplisit, kalau tidak `loadInBackground()` tidak pernah jalan. Kalau
     * cache sudah ada, kirim ulang lewat [deliverResult] agar tidak query dua kali.
     */
    override fun onStartLoading() {
        super.onStartLoading()
        val cache = cachedData
        if (cache != null) {
            Timber.d("Loader#onStartLoading — kirim ulang cache (%d pesan), tanpa query DB", cache.size)
            deliverResult(cache)
        } else {
            Timber.d("Loader#onStartLoading — cache kosong, panggil forceLoad()")
            forceLoad()
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // 2. loadInBackground() — WORKER THREAD, inti pekerjaan Loader
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Berjalan di **background thread** yang dikelola LoaderManager. Sama seperti
     * `AsyncTask.doInBackground()`, **dilarang** menyentuh View dari sini.
     *
     * Perhatikan: Loader tidak punya kanal `publishProgress`, jadi progres tidak bisa
     * dilaporkan bertahap — UI hanya menampilkan ProgressBar indeterminate sampai
     * `onLoadFinished()` terpanggil.
     *
     * @return daftar pesan hasil query; [emptyList] bila query gagal.
     */
    override fun loadInBackground(): List<ChatEntity> {
        val threadName = Thread.currentThread().name
        Timber.d("Loader#loadInBackground MULAI — thread=%s (harus BUKAN main)", threadName)

        return try {
            SystemClock.sleep(SIMULATED_WORK_MS) // simulasi kerja berat

            // Query blocking; dijamin bukan main thread — kalau main thread,
            // Room melempar IllegalStateException.
            val dao = AppDatabase.getInstance(context).chatDao()
            val result = dao.getAllChatsSync()

            Timber.d("Loader#loadInBackground SELESAI — %d pesan, thread=%s", result.size, threadName)
            result
        } catch (e: Exception) {
            // Loader tidak punya kanal error khusus — kegagalan hanya bisa dicatat
            // lalu dikembalikan sebagai list kosong (salah satu kelemahannya).
            Timber.e(e, "Loader#loadInBackground gagal memuat riwayat")
            emptyList()
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // 3. deliverResult() — MAIN THREAD, jembatan hasil → onLoadFinished()
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Berjalan di **main thread**. Di-override untuk menyimpan [cachedData] sebelum
     * hasil diteruskan ke `LoaderCallbacks.onLoadFinished()`.
     *
     * Pengecekan [isReset]/[isStarted] mencegah pengiriman hasil ke Activity yang
     * sudah tidak aktif.
     */
    override fun deliverResult(data: List<ChatEntity>?) {
        if (isReset) {
            Timber.d("Loader#deliverResult diabaikan — Loader sudah di-reset")
            return
        }
        cachedData = data
        if (isStarted) {
            Timber.d("Loader#deliverResult — teruskan %d pesan ke onLoadFinished()", data?.size ?: 0)
            super.deliverResult(data)
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // 4. onStopLoading() — MAIN THREAD, Activity berhenti tampil
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Dipanggil saat Loader di-stop (misalnya Activity masuk `onStop()`).
     * [cancelLoad] membatalkan query yang masih berjalan; cache **tidak** dibuang
     * supaya bisa dikirim ulang ketika Activity kembali.
     */
    override fun onStopLoading() {
        super.onStopLoading()
        Timber.d("Loader#onStopLoading — batalkan load yang sedang berjalan")
        cancelLoad()
    }

    // ════════════════════════════════════════════════════════════════════════
    // 5. onReset() — MAIN THREAD, Loader dibuang permanen
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Dipanggil saat Loader benar-benar dibuang (Activity `finish()`, bukan sekadar
     * rotasi). Tempat melepas semua resource — di sini: membuang cache.
     * Setelah ini, `LoaderCallbacks.onLoaderReset()` dipanggil di Activity.
     */
    override fun onReset() {
        super.onReset()
        onStopLoading()
        cachedData = null
        Timber.d("Loader#onReset — cache dibuang, Loader siap di-GC")
    }
}
