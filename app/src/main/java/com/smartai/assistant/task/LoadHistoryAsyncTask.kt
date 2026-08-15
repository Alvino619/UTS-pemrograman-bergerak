// @file:Suppress diperlukan karena baris `import android.os.AsyncTask` di bawah berada
// di luar jangkauan anotasi @Suppress milik class — tanpa ini compiler tetap memunculkan
// warning "AsyncTask is deprecated" pada import-nya.
@file:Suppress("DEPRECATION")

package com.smartai.assistant.task

import android.os.AsyncTask
import android.os.SystemClock
import com.smartai.assistant.data.local.dao.ChatDao
import com.smartai.assistant.data.local.entity.ChatEntity
import com.smartai.assistant.ui.history.HistoryActivity
import timber.log.Timber
import java.lang.ref.WeakReference

/**
 * Memuat seluruh riwayat chat dari database memakai **[AsyncTask]** — materi
 * background task klasik.
 *
 * ## Kenapa AsyncTask sudah deprecated (sejak Android 11 / API 30)
 * 1. **Kebocoran memori.** AsyncTask umumnya ditulis sebagai inner class yang memegang
 *    referensi kuat ke Activity. Saat layar dirotasi, Activity lama dihancurkan tetapi
 *    task masih berjalan dan menahannya di memori. Di sini masalah itu ditekan dengan
 *    [WeakReference] ([hostRef]) — tapi itu tetap penanganan manual yang mudah terlupa.
 * 2. **Tidak selamat dari configuration change.** Rotasi layar = pekerjaan diulang dari
 *    nol (atau hasilnya dibuang), karena AsyncTask tidak punya konsep lifecycle.
 * 3. **Penanganan error buruk.** Exception di [doInBackground] tidak otomatis sampai ke
 *    [onPostExecute]; harus ditangkap manual seperti pada blok `try/catch` di bawah.
 * 4. **Eksekusi serial.** Sejak API 13 semua AsyncTask antre pada satu `SERIAL_EXECUTOR`,
 *    sehingga satu task lambat memblokir task lain.
 *
 * ## Padanan modern (yang dipakai layar lain di app ini)
 * ```kotlin
 * // ChatViewModel / ListViewModel — lifecycle-aware, selamat dari rotasi, cancel otomatis
 * viewModelScope.launch {
 *     val history = withContext(Dispatchers.IO) { chatDao.getAllChatsSync() }
 *     _history.value = history
 * }
 * ```
 * Kelas ini tetap ditulis untuk **pemenuhan materi CPMK background task klasik**, bukan
 * sebagai contoh yang layak ditiru pada pengembangan modern.
 *
 * ## Urutan pemanggilan lifecycle AsyncTask
 * ```
 * execute()
 *    └─> onPreExecute()      ← MAIN thread   : siapkan UI (tampilkan ProgressBar)
 *         └─> doInBackground()  ← WORKER thread: query database (blocking)
 *              │    └─> publishProgress(n) ──► onProgressUpdate(n) ← MAIN thread
 *              └─> onPostExecute(result)   ← MAIN thread: render hasil ke RecyclerView
 * ```
 *
 * @param chatDao DAO Room untuk query sinkron (lihat [ChatDao.getAllChatsSync]).
 * @param host Activity pemanggil; disimpan sebagai [WeakReference] agar Activity yang
 *   sudah dihancurkan tetap bisa di-GC meskipun task masih berjalan.
 */
@Suppress("DEPRECATION") // android.os.AsyncTask deprecated API 30 — sengaja, materi CPMK
class LoadHistoryAsyncTask(
    private val chatDao: ChatDao,
    host: HistoryActivity
) : AsyncTask<Void, Int, List<ChatEntity>>() {

    companion object {
        /** Titik-titik progres yang "dilaporkan" ke UI untuk mensimulasikan loading bertahap. */
        private val PROGRESS_STEPS = intArrayOf(15, 40, 65, 90)

        /** Jeda antar-step (ms) — murni simulasi kerja berat agar ProgressBar sempat terlihat. */
        private const val STEP_DELAY_MS = 250L
    }

    /**
     * Referensi lemah ke Activity.
     *
     * Kalau Activity sudah `finish()` saat task selesai, `hostRef.get()` mengembalikan
     * `null` dan UI tidak disentuh — mencegah `WindowLeaked`/NPE sekaligus memori bocor.
     */
    private val hostRef = WeakReference(host)

    /** Pesan error dari worker thread, dibaca kembali di [onPostExecute] (main thread). */
    private var errorMessage: String? = null

    // ════════════════════════════════════════════════════════════════════════
    // 1. onPreExecute() — MAIN THREAD, dipanggil tepat sebelum doInBackground()
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Berjalan di **main thread**, jadi aman menyentuh View.
     * Dipakai untuk menyiapkan UI: tampilkan ProgressBar & sembunyikan list/empty state.
     */
    override fun onPreExecute() {
        super.onPreExecute()
        Timber.d("AsyncTask#onPreExecute — thread=%s", Thread.currentThread().name)
        hostRef.get()?.showLoading()
    }

    // ════════════════════════════════════════════════════════════════════════
    // 2. doInBackground() — WORKER THREAD, satu-satunya method yang TIDAK di main thread
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Berjalan di **background thread** (pool internal AsyncTask, nama thread biasanya
     * `AsyncTask #1`). **Dilarang keras** menyentuh View dari sini — satu-satunya jalur
     * ke UI adalah [publishProgress].
     *
     * Isinya: query blocking [ChatDao.getAllChatsSync] plus beberapa [publishProgress]
     * untuk mensimulasikan progres loading bertahap.
     *
     * @return daftar pesan hasil query; [emptyList] bila terjadi error atau task dibatalkan.
     */
    override fun doInBackground(vararg params: Void?): List<ChatEntity> {
        val threadName = Thread.currentThread().name
        Timber.d("AsyncTask#doInBackground MULAI — thread=%s (harus BUKAN main)", threadName)

        return try {
            // Simulasi progres: laporkan beberapa tahap sebelum query benar-benar dijalankan.
            PROGRESS_STEPS.forEach { step ->
                // isCancelled dicek tiap langkah supaya cancel(true) benar-benar menghentikan kerja.
                if (isCancelled) {
                    Timber.d("AsyncTask#doInBackground dibatalkan pada progres %d%%", step)
                    return emptyList()
                }
                SystemClock.sleep(STEP_DELAY_MS)   // pura-pura kerja berat
                publishProgress(step)              // ──► memicu onProgressUpdate() di main thread
            }

            // Query sinkron ke Room. Kalau method ini terpanggil di main thread,
            // Room langsung melempar IllegalStateException — bukti bahwa kita benar
            // berada di worker thread ketika tidak ada exception yang muncul.
            val result = chatDao.getAllChatsSync()
            publishProgress(100)

            Timber.d("AsyncTask#doInBackground SELESAI — %d pesan, thread=%s", result.size, threadName)
            result
        } catch (e: Exception) {
            // AsyncTask tidak meneruskan exception ke onPostExecute — harus ditangkap manual.
            Timber.e(e, "AsyncTask#doInBackground gagal memuat riwayat")
            errorMessage = e.message ?: e::class.java.simpleName
            emptyList()
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // 3. onProgressUpdate() — MAIN THREAD, dipicu setiap publishProgress()
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Berjalan di **main thread**. Dipanggil (asinkron) setiap kali [doInBackground]
     * memanggil `publishProgress()`.
     *
     * ProgressBar-nya sendiri **indeterminate** — putarannya tidak merepresentasikan
     * persentase apa pun — jadi nilai progres ditampilkan sebagai teks pendamping
     * ("Memuat riwayat… 40%") agar perubahan progres tetap terlihat oleh pengguna.
     *
     * @param values nilai progres; `values[0]` = persentase 0..100.
     */
    override fun onProgressUpdate(vararg values: Int?) {
        super.onProgressUpdate(*values)
        val percent = values.firstOrNull() ?: return
        Timber.d("AsyncTask#onProgressUpdate %d%% — thread=%s", percent, Thread.currentThread().name)
        hostRef.get()?.showLoadingProgress(percent)
    }

    // ════════════════════════════════════════════════════════════════════════
    // 4. onPostExecute() — MAIN THREAD, menerima nilai balik doInBackground()
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Berjalan di **main thread** setelah [doInBackground] selesai (dan hanya jika task
     * tidak dibatalkan — kalau dibatalkan, [onCancelled] yang dipanggil).
     *
     * Tugasnya: sembunyikan ProgressBar lalu kirim hasil ke RecyclerView.
     *
     * @param result daftar pesan dari [doInBackground].
     */
    override fun onPostExecute(result: List<ChatEntity>) {
        super.onPostExecute(result)
        Timber.d(
            "AsyncTask#onPostExecute — %d pesan diterima, thread=%s",
            result.size, Thread.currentThread().name
        )

        // Activity mungkin sudah dihancurkan selagi task berjalan → jangan sentuh UI.
        val host = hostRef.get()
        if (host == null || host.isFinishing || host.isDestroyed) {
            Timber.w("AsyncTask#onPostExecute dilewati — HistoryActivity sudah tidak hidup")
            return
        }
        host.showHistory(result, source = "AsyncTask", errorMessage = errorMessage)
    }

    // ════════════════════════════════════════════════════════════════════════
    // 5. onCancelled() — MAIN THREAD, menggantikan onPostExecute() saat cancel()
    // ════════════════════════════════════════════════════════════════════════
    /**
     * Berjalan di **main thread** ketika task dibatalkan lewat `cancel(true)`
     * (di app ini: pada `HistoryActivity.onDestroy()`). [onPostExecute] tidak akan
     * dipanggil, jadi pembersihan UI dilakukan di sini.
     */
    override fun onCancelled() {
        super.onCancelled()
        Timber.d("AsyncTask#onCancelled — task dibatalkan, ProgressBar disembunyikan")
        hostRef.get()?.hideLoading()
    }
}
