package com.smartai.assistant

import android.app.Application
import com.smartai.assistant.di.AppContainer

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
}
