package com.smartai.assistant.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import timber.log.Timber

/**
 * Helper pemeriksaan koneksi internet berbasis [ConnectivityManager] + [NetworkCapabilities].
 *
 * ## Kenapa NetworkCapabilities, bukan `activeNetworkInfo`
 * `ConnectivityManager.getActiveNetworkInfo()` sudah deprecated sejak API 29 dan hanya
 * memberi tahu apakah radio WiFi/data **menyala** — bukan apakah internetnya benar-benar
 * jalan. [NetworkCapabilities] memisahkan dua hal itu lewat dua capability:
 *
 * | Capability                  | Artinya                                                         |
 * |-----------------------------|-----------------------------------------------------------------|
 * | `NET_CAPABILITY_INTERNET`   | jaringan ini **diklaim** bisa menjangkau internet                |
 * | `NET_CAPABILITY_VALIDATED`  | sistem sudah **membuktikannya** lewat probe HTTP ke server Google |
 *
 * Keduanya dicek bersamaan supaya kasus klasik "terhubung WiFi hotel tapi belum login
 * captive portal" tetap terdeteksi sebagai **tidak ada internet**.
 *
 * ## Izin yang dibutuhkan
 * `android.permission.ACCESS_NETWORK_STATE` — sudah dideklarasikan di `AndroidManifest.xml`.
 *
 * ## Catatan penting
 * Pengecekan ini adalah **snapshot** — statusnya bisa berubah sedetik setelah dipanggil.
 * Jadi hasilnya dipakai sebagai *gerbang awal* (hindari request yang pasti gagal), bukan
 * pengganti error handling: panggilan REST tetap harus membungkus [java.io.IOException]
 * (lihat [com.smartai.assistant.data.repository.ItemRemoteRepository.safeApiCall]).
 *
 * @see com.smartai.assistant.data.repository.ChatRepository.requestAiResponse
 */
object NetworkUtils {

    /** Nilai balik [getConnectionType] saat perangkat terhubung lewat WiFi. */
    const val TYPE_WIFI = "WiFi"

    /** Nilai balik [getConnectionType] saat perangkat terhubung lewat data seluler. */
    const val TYPE_CELLULAR = "Seluler"

    /** Nilai balik [getConnectionType] saat tidak ada koneksi internet yang valid. */
    const val TYPE_NONE = "Tidak Ada Koneksi"

    /**
     * Nilai balik [getConnectionType] untuk transport selain WiFi/seluler
     * (Ethernet pada emulator, VPN, Bluetooth tethering). Di luar tiga nilai utama,
     * tapi diperlukan agar koneksi yang sebenarnya aktif tidak salah dilaporkan
     * sebagai [TYPE_NONE].
     */
    const val TYPE_OTHER = "Jaringan Lain"

    /**
     * Mengecek apakah perangkat benar-benar punya akses internet saat ini.
     *
     * Alur:
     * 1. Ambil [ConnectivityManager] lewat `getSystemService(ConnectivityManager::class.java)`.
     * 2. Ambil [ConnectivityManager.getActiveNetwork] — `null` berarti tidak ada jaringan aktif.
     * 3. Ambil [NetworkCapabilities] jaringan tersebut.
     * 4. Pastikan punya `NET_CAPABILITY_INTERNET` **dan** `NET_CAPABILITY_VALIDATED`.
     *
     * @param context Context apa pun (Activity/Application) — hanya dipakai untuk
     *   mengambil system service, tidak disimpan.
     * @return `true` jika ada koneksi internet yang sudah tervalidasi.
     */
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
            ?: return false

        // activeNetwork = jaringan default yang dipakai app saat ini; null saat mode pesawat.
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

        val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val isValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

        return hasInternet && isValidated
    }

    /**
     * Mengembalikan jenis koneksi aktif dalam bentuk teks siap tampil.
     *
     * Transport dicek lewat [NetworkCapabilities.hasTransport]:
     * - `TRANSPORT_WIFI`     → [TYPE_WIFI]
     * - `TRANSPORT_CELLULAR` → [TYPE_CELLULAR]
     * - transport lain       → [TYPE_OTHER]
     * - tidak ada internet valid → [TYPE_NONE]
     *
     * @param context Context apa pun; tidak disimpan.
     * @return salah satu dari [TYPE_WIFI], [TYPE_CELLULAR], [TYPE_OTHER], atau [TYPE_NONE].
     */
    fun getConnectionType(context: Context): String {
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
            ?: return TYPE_NONE

        val network = connectivityManager.activeNetwork ?: return TYPE_NONE
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return TYPE_NONE

        // Jaringan tanpa internet tervalidasi tetap dianggap "tidak ada koneksi",
        // konsisten dengan isNetworkAvailable().
        val hasValidatedInternet =
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        if (!hasValidatedInternet) return TYPE_NONE

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)     -> TYPE_WIFI
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> TYPE_CELLULAR
            else                                                              -> TYPE_OTHER
        }
    }

    /**
     * Versi [isNetworkAvailable] yang sekalian menulis hasilnya ke Logcat.
     * Dipakai di titik-titik integrasi (repository/receiver) agar status koneksi
     * saat sebuah keputusan diambil bisa ditelusuri.
     *
     * @param context Context apa pun; tidak disimpan.
     * @param tag Penanda pemanggil yang ikut dicetak di log.
     */
    fun isNetworkAvailable(context: Context, tag: String): Boolean {
        val available = isNetworkAvailable(context)
        Timber.d("[%s] koneksi=%s, jenis=%s", tag, available, getConnectionType(context))
        return available
    }
}
