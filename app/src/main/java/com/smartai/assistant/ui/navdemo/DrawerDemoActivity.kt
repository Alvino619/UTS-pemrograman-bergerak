package com.smartai.assistant.ui.navdemo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.addCallback
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.smartai.assistant.R
import com.smartai.assistant.databinding.ActivityDrawerDemoBinding

/**
 * Demo Navigation Drawer: [androidx.drawerlayout.widget.DrawerLayout] +
 * [com.google.android.material.navigation.NavigationView] + Jetpack Navigation Component.
 *
 * - [ActionBarDrawerToggle] menghubungkan ikon hamburger di Toolbar dengan buka/tutup
 *   drawer, termasuk animasi hamburger <-> panah bawaan.
 * - Item drawer yang ID-nya cocok dengan destination di `nav_graph_drawer.xml` dinavigasi
 *   lewat [NavigationUI.onNavDestinationSelected], lalu drawer ditutup otomatis.
 * - Item "Logout" BUKAN NavGraph destination (hanya aksi) — ditangani manual lebih dulu
 *   di [setupNavigationView], sebelum didelegasikan ke NavigationUI.
 * - [setupBackHandling]: tombol back menutup drawer dulu jika sedang terbuka, baru
 *   melanjutkan navigasi back seperti biasa.
 */
class DrawerDemoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDrawerDemoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDrawerDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_drawer) as NavHostFragment
        val navController = navHostFragment.navController

        setupDrawerToggle()
        setupNavigationView(navController)
        setupBackHandling()
    }

    /** Ikon hamburger di Toolbar <-> buka/tutup drawer, dengan animasi bawaan. */
    private fun setupDrawerToggle() {
        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.cd_drawer_open,
            R.string.cd_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
    }

    private fun setupNavigationView(navController: NavController) {
        // Ditulis manual (bukan NavigationView.setupWithNavController) karena butuh
        // menyisipkan penanganan khusus untuk "Logout" — setupWithNavController akan
        // MENIMPA listener ini kalau dipanggil setelahnya.
        binding.navView.setNavigationItemSelectedListener { menuItem ->
            if (menuItem.itemId == R.id.nav_logout) {
                Toast.makeText(this, R.string.toast_logout_demo, Toast.LENGTH_SHORT).show()
                binding.drawerLayout.closeDrawer(GravityCompat.START)
                true
            } else {
                val handled = NavigationUI.onNavDestinationSelected(menuItem, navController)
                if (handled) binding.drawerLayout.closeDrawer(GravityCompat.START)
                handled
            }
        }

        // Meniru sebagian perilaku setupWithNavController(): sinkronkan item yang
        // ter-highlight saat destination berubah lewat jalur lain (mis. tombol back),
        // tanpa menimpa listener kustom di atas.
        navController.addOnDestinationChangedListener { _, destination, _ ->
            binding.navView.menu.findItem(destination.id)?.isChecked = true
        }
    }

    /** Tombol back: tutup drawer dulu jika terbuka, baru navigasi back seperti biasa. */
    private fun setupBackHandling() {
        onBackPressedDispatcher.addCallback(this) {
            if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                binding.drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    /** Slide-in dari kiri / slide-out ke kanan saat kembali ke NavDemoMenuActivity. */
    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
