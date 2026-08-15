package com.smartai.assistant.ui.navdemo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.smartai.assistant.R
import com.smartai.assistant.databinding.ActivityBottomNavDemoBinding

/**
 * Demo Bottom Navigation: [com.google.android.material.bottomnavigation.BottomNavigationView]
 * + Jetpack Navigation Component.
 *
 * 4 destination (Beranda/Daftar/Riwayat/Profil) didefinisikan di `nav_graph_bottom.xml`.
 * [setupWithNavController] menghubungkan tap item -> `navController.navigate()`, dan
 * sebaliknya memperbarui item terpilih saat destination berubah (mis. tombol back).
 *
 * Warna item aktif/tidak aktif mengikuti tema Material 3 aplikasi secara otomatis
 * (colorSecondaryContainer/colorOnSecondaryContainer untuk item terpilih) — tidak perlu
 * ColorStateList manual.
 */
class BottomNavDemoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBottomNavDemoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBottomNavDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_bottom) as NavHostFragment
        binding.bottomNav.setupWithNavController(navHostFragment.navController)

        // C. Badge/counter contoh (opsional) — angka statis di item "Riwayat"
        binding.bottomNav.getOrCreateBadge(R.id.riwayatFragment).apply {
            isVisible = true
            number = 3
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    /** Slide-in dari kiri / slide-out ke kanan saat kembali ke NavDemoMenuActivity. */
    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
