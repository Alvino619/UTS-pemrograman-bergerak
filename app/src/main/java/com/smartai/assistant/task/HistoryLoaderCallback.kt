package com.smartai.assistant.task

import android.content.Context
import android.os.Bundle
import androidx.loader.app.LoaderManager
import androidx.loader.content.Loader
import com.smartai.assistant.data.local.entity.ChatEntity
import timber.log.Timber

/**
 * Implementasi [LoaderManager.LoaderCallbacks] untuk riwayat chat — bagian "callback"
 * dari materi AsyncTaskLoader.
 *
 * Kelas ini sengaja dipisah dari Activity dan hanya berbicara lewat lambda
 * ([onLoading]/[onData]/[onReset]), sehingga:
 * - logika callback bisa dipakai ulang oleh Fragment/Activity mana pun, dan
 * - unit-nya mudah dibaca sebagai satu kesatuan siklus Loader.
 *
 * [com.smartai.assistant.ui.history.HistoryActivity] tetap mengimplementasikan
 * `LoaderManager.LoaderCallbacks` (agar bisa memanggil
 * `LoaderManager.getInstance(this).initLoader(id, null, this)` sesuai pola standar),
 * lalu **mendelegasikan** ketiga method-nya ke instance kelas ini.
 *
 * ## Tiga method wajib LoaderCallbacks
 * | Method            | Kapan dipanggil                                            | Thread |
 * |-------------------|------------------------------------------------------------|--------|
 * | [onCreateLoader]  | sekali, saat Loader dengan `id` tsb belum pernah dibuat     | main   |
 * | [onLoadFinished]  | setiap kali Loader mengirim hasil (termasuk setelah rotasi) | main   |
 * | [onLoaderReset]   | saat Loader dibuang permanen — data lama tidak valid lagi   | main   |
 *
 * @param context Context untuk membuat [HistoryAsyncTaskLoader]. Aman menerima Activity:
 *   `Loader` menyimpan `applicationContext`, bukan Activity-nya.
 * @param onLoading Dipanggil saat Loader baru dibuat → UI menampilkan ProgressBar.
 * @param onData Dipanggil saat data siap → UI menyembunyikan ProgressBar & mengisi RecyclerView.
 * @param onReset Dipanggil saat Loader di-reset → UI membuang referensi ke data lama.
 */
class HistoryLoaderCallback(
    private val context: Context,
    private val onLoading: () -> Unit,
    private val onData: (List<ChatEntity>) -> Unit,
    private val onReset: () -> Unit
) : LoaderManager.LoaderCallbacks<List<ChatEntity>> {

    /**
     * Berjalan di **main thread**. LoaderManager memanggil ini hanya ketika Loader dengan
     * `id` bersangkutan belum ada — setelah rotasi layar, Loader lama dipakai kembali dan
     * method ini **tidak** dipanggil lagi (inilah keunggulannya atas AsyncTask).
     *
     * @param id ID Loader (lihat `HistoryActivity.HISTORY_LOADER_ID`).
     * @param args Bundle argumen opsional dari `initLoader`; tidak dipakai di sini.
     * @return instance [HistoryAsyncTaskLoader] yang akan dikelola LoaderManager.
     */
    override fun onCreateLoader(id: Int, args: Bundle?): Loader<List<ChatEntity>> {
        Timber.d("LoaderCallbacks#onCreateLoader id=%d — buat HistoryAsyncTaskLoader", id)
        onLoading()
        return HistoryAsyncTaskLoader(context)
    }

    /**
     * Berjalan di **main thread** setiap kali Loader selesai memuat data — juga dipanggil
     * ulang dengan data cache setelah configuration change, tanpa query database lagi.
     *
     * @param loader Loader pengirim hasil.
     * @param data Daftar pesan hasil `loadInBackground()`.
     */
    override fun onLoadFinished(loader: Loader<List<ChatEntity>>, data: List<ChatEntity>) {
        Timber.d(
            "LoaderCallbacks#onLoadFinished — %d pesan, thread=%s",
            data.size, Thread.currentThread().name
        )
        onData(data)
    }

    /**
     * Berjalan di **main thread** ketika Loader di-reset/dibuang (Activity `finish()`,
     * atau `restartLoader`). Data lama dianggap tidak valid lagi, jadi UI harus
     * melepaskan referensinya — di sini: mengosongkan list adapter.
     *
     * @param loader Loader yang baru saja di-reset.
     */
    override fun onLoaderReset(loader: Loader<List<ChatEntity>>) {
        Timber.d("LoaderCallbacks#onLoaderReset — kosongkan data lama dari adapter")
        onReset()
    }
}
