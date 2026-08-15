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
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\t\u001a\u00020\nH\u0002J\b\u0010\u000b\u001a\u00020\nH\u0002J\b\u0010\f\u001a\u00020\nH\u0016R\u001b\u0010\u0003\u001a\u00020\u00048FX\u0086\u0084\u0002\u00a2\u0006\f\n\u0004\b\u0007\u0010\b\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006\r"}, d2 = {"Lcom/smartai/assistant/SmartAiApplication;", "Landroid/app/Application;", "()V", "container", "Lcom/smartai/assistant/di/AppContainer;", "getContainer", "()Lcom/smartai/assistant/di/AppContainer;", "container$delegate", "Lkotlin/Lazy;", "applyDynamicColors", "", "applySavedTheme", "onCreate", "app_debug"})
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
    
    @java.lang.Override()
    public void onCreate() {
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
    private final void applyDynamicColors() {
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
    private final void applySavedTheme() {
    }
}