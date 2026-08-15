package com.smartai.assistant.ui.navdemo;

/**
 * Demo Navigation Drawer: [androidx.drawerlayout.widget.DrawerLayout] +
 * [com.google.android.material.navigation.NavigationView] + Jetpack Navigation Component.
 *
 * - [ActionBarDrawerToggle] menghubungkan ikon hamburger di Toolbar dengan buka/tutup
 *  drawer, termasuk animasi hamburger <-> panah bawaan.
 * - Item drawer yang ID-nya cocok dengan destination di `nav_graph_drawer.xml` dinavigasi
 *  lewat [NavigationUI.onNavDestinationSelected], lalu drawer ditutup otomatis.
 * - Item "Logout" BUKAN NavGraph destination (hanya aksi) — ditangani manual lebih dulu
 *  di [setupNavigationView], sebelum didelegasikan ke NavigationUI.
 * - [setupBackHandling]: tombol back menutup drawer dulu jika sedang terbuka, baru
 *  melanjutkan navigasi back seperti biasa.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0005\u001a\u00020\u0006H\u0016J\u0012\u0010\u0007\u001a\u00020\u00062\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0014J\b\u0010\n\u001a\u00020\u0006H\u0002J\b\u0010\u000b\u001a\u00020\u0006H\u0002J\u0010\u0010\f\u001a\u00020\u00062\u0006\u0010\r\u001a\u00020\u000eH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000f"}, d2 = {"Lcom/smartai/assistant/ui/navdemo/DrawerDemoActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "binding", "Lcom/smartai/assistant/databinding/ActivityDrawerDemoBinding;", "finish", "", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "setupBackHandling", "setupDrawerToggle", "setupNavigationView", "navController", "Landroidx/navigation/NavController;", "app_debug"})
public final class DrawerDemoActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.smartai.assistant.databinding.ActivityDrawerDemoBinding binding;
    
    public DrawerDemoActivity() {
        super();
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    /**
     * Ikon hamburger di Toolbar <-> buka/tutup drawer, dengan animasi bawaan.
     */
    private final void setupDrawerToggle() {
    }
    
    private final void setupNavigationView(androidx.navigation.NavController navController) {
    }
    
    /**
     * Tombol back: tutup drawer dulu jika terbuka, baru navigasi back seperti biasa.
     */
    private final void setupBackHandling() {
    }
    
    /**
     * Slide-in dari kiri / slide-out ke kanan saat kembali ke NavDemoMenuActivity.
     */
    @java.lang.Override()
    public void finish() {
    }
}