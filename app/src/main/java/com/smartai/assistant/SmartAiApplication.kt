package com.smartai.assistant

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.color.DynamicColors
import com.smartai.assistant.data.local.PreferenceManager
import com.smartai.assistant.di.AppContainer
import timber.log.Timber

/**
 * Custom Application class untuk menginisialisasi [AppContainer] (DI manual).
 *
 * Dideklarasikan `by lazy` sehingga [AppContainer] hanya dibuat saat pertama
 * kali diakses — biasanya ketika Activity pertama (`SplashActivity`) dibuat.
 *
 * ## Cara mengakses dari Activity
 * ```kotlin
 * val container = (application as SmartAiApplication).container
 * val factory   = container.chatViewModelFactory(sessionId)
 * val viewModel = ViewModelProvider(this, factory)[ChatViewModel::class.java]
 * ```
 *
 * Didaftarkan di `AndroidManifest.xml` via `android:name=".SmartAiApplication"`.
 */
class SmartAiApplication : Application() {

    /**
     * Container DI utama aplikasi.
     * Lazy — dibuat sekali saat pertama kali diakses, bertahan selama proses hidup.
     */
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())
        applySavedTheme()
        applyDynamicColors()
    }

    /**
     * Mengaktifkan **Material You**: pada Android 12+ (API 31) seluruh peran warna diambil
     * dari wallpaper pengguna, sehingga aplikasi terasa menyatu dengan sistem.
     *
     * Di bawah API 31 pemanggilan ini tidak melakukan apa-apa dan palet buatan sendiri di
     * `res/values/colors.xml` yang dipakai — jadi aman dipanggil tanpa pengecekan versi.
     *
     * Hapus baris ini bila warna identitas aplikasi harus selalu tampil apa adanya
     * (mis. untuk penilaian tampilan yang mengharapkan palet tetap).
     */
    private fun applyDynamicColors() {
        DynamicColors.applyToActivitiesIfAvailable(this)
    }

    /**
     * Menerapkan preferensi tema **sebelum** Activity mana pun tampil.
     *
     * [Application.onCreate] berjalan lebih dulu daripada Activity pertama, jadi tema
     * yang benar sudah aktif sejak SplashActivity — tanpa ini, layar sempat berkedip
     * dengan tema terang lalu berganti gelap saat pengguna membuka Settings.
     *
     * Pembacaan preferensi di sini sengaja **sinkron** ([PreferenceManager] memakai
     * SharedPreferences): menunggu nilai secara asinkron di titik ini justru
     * menyebabkan kedipan yang ingin dihindari.
     */
    private fun applySavedTheme() {
        val darkMode = PreferenceManager.getInstance(this).isDarkModeEnabled()
        AppCompatDelegate.setDefaultNightMode(
            if (darkMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )
    }
}
