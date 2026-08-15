package com.smartai.assistant.ui.history

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.smartai.assistant.R
import com.smartai.assistant.SmartAiApplication
import com.smartai.assistant.data.local.entity.ChatEntity
import com.smartai.assistant.databinding.ActivityHistoryBinding
import com.smartai.assistant.task.HistoryLoaderCallback
import com.smartai.assistant.task.LoadHistoryAsyncTask
import com.smartai.assistant.utils.applySystemBarInsets
import timber.log.Timber

/**
 * Layar riwayat percakapan — sekaligus **demo materi background task klasik**.
 *
 * Riwayat dimuat secara asynchronous lewat salah satu dari dua pendekatan:
 * 1. [LoadHistoryAsyncTask] — `android.os.AsyncTask` (deprecated API 30).
 * 2. [com.smartai.assistant.task.HistoryAsyncTaskLoader] +
 *    [HistoryLoaderCallback] — `androidx.loader.content.AsyncTaskLoader` (deprecated API 30).
 *
 * Pendekatan yang dipakai ditentukan [DEFAULT_USE_LOADER], dan bisa ditimpa per-Intent
 * lewat extra [EXTRA_USE_LOADER] sehingga keduanya bisa diuji tanpa mengubah kode:
 * ```kotlin
 * Intent(context, HistoryActivity::class.java)
 *     .putExtra(HistoryActivity.EXTRA_USE_LOADER, false)   // pakai AsyncTask
 * ```
 *
 * ## (a) Kenapa AsyncTask & AsyncTaskLoader digantikan Coroutine/ViewModel
 * - **Tidak sadar lifecycle.** AsyncTask tidak tahu Activity-nya sudah mati → rawan
 *   memory leak dan `IllegalStateException` saat menyentuh View yang sudah hilang.
 *   Penambalannya manual: `WeakReference` + cek `isFinishing` + `cancel(true)` di
 *   `onDestroy()` — semuanya terlihat di file ini.
 * - **Configuration change.** AsyncTask mengulang pekerjaan dari nol setiap rotasi.
 *   Loader memang menyelesaikan itu, tapi dengan API bertele-tele (`onStartLoading`,
 *   `deliverResult`, `onReset`, cache manual) untuk hasil yang di ViewModel cukup
 *   satu baris `stateIn(viewModelScope, ...)`.
 * - **Error handling.** Keduanya tidak punya kanal error: exception harus ditangkap
 *   manual di dalam worker lalu "diselundupkan" lewat field/nilai balik.
 * - **Concurrency.** Semua AsyncTask antre pada satu executor serial (sejak API 13),
 *   sedangkan coroutine bebas memilih Dispatcher dan bisa dikomposisi (`async`, `flow`).
 * - **Reaktivitas.** Keduanya sekali-jalan; Room + `Flow` otomatis memancarkan data
 *   terbaru setiap tabel `chats` berubah — persis yang dipakai [com.smartai.assistant.ui.chat.ChatViewModel].
 *
 * Padanan modern untuk seluruh isi layar ini:
 * ```kotlin
 * // HistoryViewModel
 * val history = repository.getAllMessages()
 *     .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
 * // HistoryActivity
 * lifecycleScope.launch {
 *     repeatOnLifecycle(Lifecycle.State.STARTED) {
 *         viewModel.history.collect { adapter.submitList(it) }
 *     }
 * }
 * ```
 *
 * ## (b) Kenapa tetap didemonstrasikan di sini
 * Keduanya adalah materi CPMK "background task klasik" yang dinilai: mahasiswa perlu
 * memahami siklus `onPreExecute → doInBackground → onProgressUpdate → onPostExecute`
 * dan `onCreateLoader → loadInBackground → onLoadFinished → onLoaderReset`, termasuk
 * kelemahannya — karena kelemahan itulah yang melahirkan Coroutine/ViewModel.
 * Kode di layar lain aplikasi ini (Chat, List) sudah memakai pendekatan modern.
 */
class HistoryActivity : AppCompatActivity(), LoaderManager.LoaderCallbacks<List<ChatEntity>> {

    companion object {
        /** ID unik Loader di dalam Activity ini (bebas, asal konsisten). */
        private const val HISTORY_LOADER_ID = 100

        /** Intent extra `Boolean` untuk memilih pendekatan saat runtime. */
        const val EXTRA_USE_LOADER = "extra_use_loader"

        /** `true` = AsyncTaskLoader (default), `false` = AsyncTask. */
        private const val DEFAULT_USE_LOADER = true
    }

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var adapter: HistoryAdapter

    /** DAO untuk query sinkron; hanya dipakai jalur AsyncTask. */
    private val chatDao by lazy { (application as SmartAiApplication).container.chatDao }

    /**
     * Referensi ke task yang sedang berjalan, supaya bisa dibatalkan di [onDestroy].
     * Kewajiban manual seperti ini yang hilang saat memakai `viewModelScope`.
     */
    @Suppress("DEPRECATION")
    private var loadTask: LoadHistoryAsyncTask? = null

    /**
     * Implementasi konkret [LoaderManager.LoaderCallbacks] (lihat [HistoryLoaderCallback]).
     * Activity mengimplementasikan interface-nya agar bisa dipakai sebagai
     * `initLoader(..., this)` sesuai pola standar, lalu mendelegasikan ke objek ini.
     */
    private val loaderCallback by lazy {
        HistoryLoaderCallback(
            context   = this,
            onLoading = { showLoading() },
            onData    = { data -> showHistory(data, source = "AsyncTaskLoader") },
            onReset   = { adapter.submitList(emptyList()) }
        )
    }

    private val useLoader: Boolean
        get() = intent.getBooleanExtra(EXTRA_USE_LOADER, DEFAULT_USE_LOADER)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()   // harus sebelum setContentView

        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.appBar.applySystemBarInsets(top = true)
        binding.historyContent.applySystemBarInsets(bottom = true)

        setupRecyclerView()

        binding.btnDeleteAll.setOnClickListener {
            showDeleteConfirmation()
        }

        Timber.d("HistoryActivity#onCreate — thread=%s", Thread.currentThread().name)
        if (useLoader) startLoaderApproach() else startAsyncTaskApproach()
    }

    private fun setupRecyclerView() {
        adapter = HistoryAdapter()
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter
    }

    // ════════════════════════════════════════════════════════════════════════
    // Pendekatan 1 — AsyncTask
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Menjalankan [LoadHistoryAsyncTask].
     *
     * `execute()` harus dipanggil dari main thread dan hanya boleh sekali per instance —
     * memanggilnya dua kali pada objek yang sama melempar `IllegalStateException`.
     * Karena itu task lama dibatalkan dulu sebelum instance baru dibuat.
     */
    @Suppress("DEPRECATION")
    private fun startAsyncTaskApproach() {
        Timber.d("Memuat riwayat dengan pendekatan: AsyncTask")
        loadTask?.cancel(true)
        loadTask = LoadHistoryAsyncTask(chatDao, this).also { it.execute() }
    }

    // ════════════════════════════════════════════════════════════════════════
    // Pendekatan 2 — AsyncTaskLoader + LoaderManager
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Menginisialisasi Loader lewat `LoaderManager.getInstance(this)`.
     *
     * `initLoader` bersifat idempoten: kalau Loader dengan ID ini sudah ada (misalnya
     * setelah rotasi layar), LoaderManager memakai ulang Loader tersebut dan langsung
     * mengirim hasil cache-nya ke [onLoadFinished] — database tidak di-query ulang.
     */
    private fun startLoaderApproach() {
        Timber.d("Memuat riwayat dengan pendekatan: AsyncTaskLoader")
        LoaderManager.getInstance(this).initLoader(HISTORY_LOADER_ID, null, this)
    }

    // ── LoaderCallbacks: didelegasikan ke HistoryLoaderCallback ──────────────

    /** @see HistoryLoaderCallback.onCreateLoader */
    override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<ChatEntity>> =
        loaderCallback.onCreateLoader(id, args)

    /** @see HistoryLoaderCallback.onLoadFinished */
    override fun onLoadFinished(loader: Loader<List<ChatEntity>>, data: List<ChatEntity>) =
        loaderCallback.onLoadFinished(loader, data)

    /** @see HistoryLoaderCallback.onLoaderReset */
    override fun onLoaderReset(loader: Loader<List<ChatEntity>>) =
        loaderCallback.onLoaderReset(loader)

    // ════════════════════════════════════════════════════════════════════════
    // State UI — dipanggil dari AsyncTask (via WeakReference) & LoaderCallbacks
    // ════════════════════════════════════════════════════════════════════════

    /** Menampilkan ProgressBar; dipanggil `onPreExecute()` / `onCreateLoader()`. */
    fun showLoading() {
        binding.layoutLoading.isVisible  = true
        binding.rvHistory.isVisible      = false
        binding.tvEmptyHistory.isVisible = false
        binding.tvLoadingProgress.text   = getString(R.string.history_loading)
    }

    /** Menyembunyikan ProgressBar tanpa mengubah isi list; dipakai saat task dibatalkan. */
    fun hideLoading() {
        binding.layoutLoading.isVisible = false
    }

    /**
     * Memperbarui teks progres di bawah ProgressBar indeterminate.
     * Dipanggil dari `onProgressUpdate()` (main thread).
     *
     * @param percent nilai progres 0..100 dari `publishProgress()`.
     */
    fun showLoadingProgress(percent: Int) {
        // ProgressBar-nya indeterminate: pastikan tetap terlihat & berputar selama proses,
        // sementara angka progres dari publishProgress() ditampilkan sebagai teks.
        binding.progressHistory.isVisible = true
        binding.tvLoadingProgress.text = getString(R.string.history_loading_progress, percent)
    }

    /**
     * Menyembunyikan ProgressBar lalu menampilkan hasil ke RecyclerView.
     * Dipanggil dari `onPostExecute()` / `onLoadFinished()` (keduanya main thread).
     *
     * @param data daftar pesan hasil query.
     * @param source label pendekatan yang dipakai — muncul di Toast & Logcat untuk verifikasi.
     * @param errorMessage pesan error dari worker thread, `null` bila sukses.
     */
    fun showHistory(data: List<ChatEntity>, source: String, errorMessage: String? = null) {
        binding.layoutLoading.isVisible  = false
        binding.rvHistory.isVisible      = data.isNotEmpty()
        binding.tvEmptyHistory.isVisible = data.isEmpty()

        adapter.submitList(data)

        if (errorMessage != null) {
            Timber.e("Gagal memuat riwayat via %s: %s", source, errorMessage)
            Toast.makeText(this, getString(R.string.history_load_error, errorMessage), Toast.LENGTH_LONG).show()
            return
        }

        Timber.d("Riwayat tampil di RecyclerView — %d pesan via %s", data.size, source)
        Toast.makeText(
            this,
            getString(R.string.history_loaded_via, data.size, source),
            Toast.LENGTH_SHORT
        ).show()
    }

    // ════════════════════════════════════════════════════════════════════════
    // Lifecycle Activity
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Membatalkan AsyncTask yang masih berjalan.
     *
     * Tanpa ini, task tetap jalan setelah Activity mati dan (kalau tidak memakai
     * `WeakReference`) menahannya di memori. Coroutine di `viewModelScope`/
     * `lifecycleScope` melakukan pembatalan ini secara otomatis.
     */
    @Suppress("DEPRECATION")
    override fun onDestroy() {
        loadTask?.cancel(true)
        loadTask = null
        super.onDestroy()
    }

    private fun showDeleteConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_all_title)
            .setMessage(R.string.delete_all_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                // TODO: Dispatch to HistoryViewModel to delete all
            }
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    /** Slide-in dari kiri / slide-out ke kanan saat kembali ke MainActivity. */
    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
