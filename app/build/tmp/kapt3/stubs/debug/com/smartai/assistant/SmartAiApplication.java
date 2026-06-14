package com.smartai.assistant;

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
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002R\u001b\u0010\u0003\u001a\u00020\u00048FX\u0086\u0084\u0002\u00a2\u0006\f\n\u0004\b\u0007\u0010\b\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006\t"}, d2 = {"Lcom/smartai/assistant/SmartAiApplication;", "Landroid/app/Application;", "()V", "container", "Lcom/smartai/assistant/di/AppContainer;", "getContainer", "()Lcom/smartai/assistant/di/AppContainer;", "container$delegate", "Lkotlin/Lazy;", "app_debug"})
public final class SmartAiApplication extends android.app.Application {
    
    /**
     * Container DI utama aplikasi.
     * Lazy — dibuat sekali saat pertama kali diakses, bertahan selama proses hidup.
     */
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy container$delegate = null;
    
    public SmartAiApplication() {
        super();
    }
    
    /**
     * Container DI utama aplikasi.
     * Lazy — dibuat sekali saat pertama kali diakses, bertahan selama proses hidup.
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.di.AppContainer getContainer() {
        return null;
    }
}