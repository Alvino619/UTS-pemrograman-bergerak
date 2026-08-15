package com.smartai.assistant.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import androidx.core.content.ContextCompat
import com.smartai.assistant.utils.NetworkUtils
import timber.log.Timber

/**
 * Menangkap broadcast sistem `CONNECTIVITY_ACTION` lalu meneruskan status koneksi terbaru
 * ke layar yang sedang aktif — dipakai [com.smartai.assistant.ui.chat.ChatActivity] untuk
 * memperbarui banner "Mode Offline" secara real-time.
 *
 * ## Registrasi STATIS vs DINAMIS
 *
 * | Aspek            | Statis (`<receiver>` di Manifest)                | Dinamis (`registerReceiver()`)                    |
 * |------------------|--------------------------------------------------|---------------------------------------------------|
 * | Didaftarkan di   | `AndroidManifest.xml`, saat aplikasi di-install   | kode Kotlin, saat runtime                         |
 * | Masa hidup       | selalu aktif — app dibangunkan meski tidak jalan  | hanya selama pemanggil `unregister` belum dipanggil |
 * | Butuh dilepas?   | tidak                                             | **wajib** `unregisterReceiver()`, kalau tidak bocor |
 * | Cocok untuk      | event langka & penting (mis. `BOOT_COMPLETED`)    | event sering yang hanya relevan saat UI terlihat  |
 *
 * **Kenapa receiver ini harus dinamis:** sejak Android 7.0 (API 24) `CONNECTIVITY_ACTION`
 * tidak lagi dikirim ke receiver yang didaftarkan lewat Manifest, dan sejak Android 8.0
 * (API 26) hampir semua broadcast implisit ikut diblokir untuk registrasi statis. Tujuannya
 * menghemat baterai: dulu setiap kali WiFi berganti, puluhan app sekaligus dibangunkan.
 * Jadi satu-satunya cara menerima event ini adalah [register] saat layar aktif dan
 * [unregister] saat layar tidak terlihat lagi.
 *
 * Bandingkan dengan [BootReceiver] yang justru **harus** statis — lihat penjelasannya di sana.
 *
 * ## Cara memakai (lihat ChatActivity)
 * ```kotlin
 * private val networkReceiver = NetworkChangeReceiver { isAvailable, type ->
 *     // dipanggil di main thread — aman menyentuh View
 * }
 * override fun onResume() { super.onResume(); networkReceiver.register(this) }
 * override fun onPause()  { networkReceiver.unregister(this); super.onPause() }
 * ```
 *
 * ## Kenapa callback interface, bukan LocalBroadcastManager
 * `LocalBroadcastManager` (androidx.localbroadcastmanager) sudah **deprecated** — dokumentasi
 * resminya menganjurkan observable (LiveData/Flow) atau callback langsung, karena
 * LocalBroadcastManager hanyalah event bus dalam-proses dengan biaya serialisasi Intent
 * tanpa manfaat lintas-proses. Di sini hasilnya diteruskan lewat [ConnectionChangeListener]
 * ke Activity, yang kemudian menyimpannya di LiveData ViewModel.
 *
 * @param listener Dipanggil setiap kali status koneksi berubah.
 */
class NetworkChangeReceiver(
    private val listener: ConnectionChangeListener
) : BroadcastReceiver() {

    /**
     * Kontrak antara receiver dan layar yang menampilkannya.
     *
     * `fun interface` (SAM) sehingga bisa ditulis sebagai lambda di sisi Activity.
     */
    fun interface ConnectionChangeListener {
        /**
         * @param isAvailable `true` jika ada internet tervalidasi.
         * @param connectionType "WiFi", "Seluler", atau "Tidak Ada Koneksi".
         */
        fun onConnectionChanged(isAvailable: Boolean, connectionType: String)
    }

    companion object {
        /**
         * Filter untuk broadcast perubahan konektivitas.
         *
         * `CONNECTIVITY_ACTION` deprecated sejak API 28 — penggantinya
         * [ConnectivityManager.registerDefaultNetworkCallback]. Broadcast-nya sendiri
         * masih dikirim ke receiver dinamis, jadi tetap berfungsi dan dipakai di sini
         * sebagai materi BroadcastReceiver.
         */
        @Suppress("DEPRECATION")
        fun intentFilter(): IntentFilter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
    }

    /**
     * Penanda apakah receiver sedang terdaftar.
     *
     * Memanggil `unregisterReceiver()` untuk receiver yang tidak terdaftar melempar
     * `IllegalArgumentException`, dan mendaftar dua kali membuat [onReceive] terpanggil
     * ganda — flag ini menjaga [register]/[unregister] tetap berpasangan.
     */
    private var isRegistered = false

    /**
     * Mendaftarkan receiver secara **dinamis**. Idempoten — aman dipanggil berulang.
     *
     * `RECEIVER_NOT_EXPORTED` memberi tahu sistem bahwa receiver ini tidak menerima
     * broadcast dari aplikasi lain. Sejak Android 13/14 flag ini wajib untuk receiver
     * dinamis; [ContextCompat.registerReceiver] menanganinya lintas versi.
     *
     * @param context Context Activity yang sedang aktif.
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
        Timber.d("NetworkChangeReceiver terdaftar (dinamis)")
    }

    /**
     * Melepas receiver. **Wajib** dipanggil berpasangan dengan [register] —
     * receiver yang tidak dilepas menahan Activity di memori (memory leak) dan
     * memicu `IntentReceiverLeaked` di Logcat.
     *
     * @param context Context yang sama dengan yang dipakai saat [register].
     */
    fun unregister(context: Context) {
        if (!isRegistered) return
        runCatching { context.unregisterReceiver(this) }
            .onFailure { Timber.w(it, "Gagal melepas NetworkChangeReceiver") }
        isRegistered = false
        Timber.d("NetworkChangeReceiver dilepas")
    }

    /**
     * Dipanggil sistem di **main thread** saat status konektivitas berubah.
     *
     * Intent-nya sendiri tidak dipercaya sebagai sumber kebenaran (extra `EXTRA_NO_CONNECTIVITY`
     * sudah deprecated dan bisa menyesatkan pada perangkat multi-jaringan). Yang dipakai adalah
     * pembacaan langsung lewat [NetworkUtils.isNetworkAvailable].
     *
     * **Penting:** `onReceive` berjalan di main thread dan dibatasi ~10 detik sebelum sistem
     * menganggap app ANR — jadi isinya harus ringan. Pekerjaan berat harus dipindahkan ke
     * Service/WorkManager.
     */
    override fun onReceive(context: Context?, intent: Intent?) {
        val ctx = context ?: return

        val isAvailable = NetworkUtils.isNetworkAvailable(ctx, tag = "NetworkChangeReceiver")
        val connectionType = NetworkUtils.getConnectionType(ctx)

        Timber.d(
            "onReceive action=%s → koneksi=%s (%s), thread=%s",
            intent?.action, isAvailable, connectionType, Thread.currentThread().name
        )

        listener.onConnectionChanged(isAvailable, connectionType)
    }
}
