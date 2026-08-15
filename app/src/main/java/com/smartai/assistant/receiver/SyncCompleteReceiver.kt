package com.smartai.assistant.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import timber.log.Timber

/**
 * Menangkap **broadcast kustom** [ACTION_SYNC_COMPLETE] yang dikirim aplikasi ini sendiri
 * setelah sinkronisasi data selesai, lalu meneruskannya ke UI untuk ditampilkan sebagai
 * Snackbar "Sinkronisasi data selesai".
 *
 * ## Alur broadcast kustom
 * ```
 * Pengirim (ListActivity; nanti: SyncService)
 *    └─ sendBroadcast(SyncCompleteReceiver.newIntent(context, itemCount))
 *          └─ sistem mencocokkan action dengan IntentFilter receiver terdaftar
 *                └─ SyncCompleteReceiver.onReceive()  ← main thread
 *                      └─ listener.onSyncComplete(itemCount)  → Snackbar di Activity
 * ```
 *
 * ## Kenapa `setPackage()` wajib di [newIntent]
 * Sejak Android 8.0 (API 26) broadcast **implisit** (Intent hanya berisi action, tanpa
 * target) tidak lagi dikirim ke receiver statis app lain, dan mengirimkannya ke seluruh
 * sistem juga membocorkan data aplikasi. `setPackage(context.packageName)` membuat
 * broadcast ini hanya beredar di dalam aplikasi sendiri — pengganti aman untuk
 * `LocalBroadcastManager` yang sudah deprecated.
 *
 * Receiver ini didaftarkan **dinamis** (bukan Manifest) karena hasilnya berupa Snackbar:
 * tidak ada gunanya membangunkan aplikasi untuk menampilkan pesan di layar yang tidak
 * terlihat. Bandingkan dengan [BootReceiver] yang harus statis.
 *
 * @param listener Dipanggil saat broadcast diterima.
 */
class SyncCompleteReceiver(
    private val listener: SyncCompleteListener
) : BroadcastReceiver() {

    /** Kontrak ke UI; `fun interface` agar bisa ditulis sebagai lambda. */
    fun interface SyncCompleteListener {
        /** @param itemCount Jumlah item yang tersinkronkan; `0` bila tidak diketahui. */
        fun onSyncComplete(itemCount: Int)
    }

    companion object {
        /** Action broadcast kustom milik aplikasi ini. */
        const val ACTION_SYNC_COMPLETE = "com.smartai.assistant.SYNC_COMPLETE"

        /** Extra: jumlah item yang berhasil disinkronkan. */
        const val EXTRA_ITEM_COUNT = "com.smartai.assistant.extra.ITEM_COUNT"

        /**
         * Membuat Intent broadcast yang siap dikirim lewat `context.sendBroadcast(...)`.
         *
         * @param context Dipakai mengambil `packageName` agar broadcast tidak keluar dari app.
         * @param itemCount Jumlah item hasil sinkronisasi.
         */
        fun newIntent(context: Context, itemCount: Int): Intent =
            Intent(ACTION_SYNC_COMPLETE).apply {
                setPackage(context.packageName)   // batasi hanya untuk aplikasi ini
                putExtra(EXTRA_ITEM_COUNT, itemCount)
            }

        /** Filter yang dipakai saat registrasi dinamis. */
        fun intentFilter(): IntentFilter = IntentFilter(ACTION_SYNC_COMPLETE)
    }

    private var isRegistered = false

    /**
     * Registrasi dinamis. `RECEIVER_NOT_EXPORTED` di sini **wajib** sejak Android 14
     * (API 34) karena [ACTION_SYNC_COMPLETE] bukan broadcast sistem — tanpa flag,
     * aplikasi crash dengan `SecurityException` saat registrasi.
     */
    fun register(context: Context) {
        if (isRegistered) return
        ContextCompat.registerReceiver(
            context,
            this,
            intentFilter(),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        isRegistered = true
        Timber.d("SyncCompleteReceiver terdaftar (dinamis)")
    }

    /** Melepas receiver — wajib berpasangan dengan [register] agar tidak bocor. */
    fun unregister(context: Context) {
        if (!isRegistered) return
        runCatching { context.unregisterReceiver(this) }
            .onFailure { Timber.w(it, "Gagal melepas SyncCompleteReceiver") }
        isRegistered = false
        Timber.d("SyncCompleteReceiver dilepas")
    }

    /**
     * Dipanggil sistem di **main thread** saat broadcast [ACTION_SYNC_COMPLETE] diterima.
     *
     * Action tetap dicek meskipun IntentFilter sudah menyaring — kebiasaan aman karena
     * satu receiver bisa saja didaftarkan untuk beberapa action sekaligus.
     */
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action != ACTION_SYNC_COMPLETE) return

        val itemCount = intent.getIntExtra(EXTRA_ITEM_COUNT, 0)
        Timber.d("onReceive %s → %d item tersinkronkan", ACTION_SYNC_COMPLETE, itemCount)

        listener.onSyncComplete(itemCount)
    }
}
