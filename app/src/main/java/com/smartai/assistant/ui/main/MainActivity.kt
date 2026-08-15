package com.smartai.assistant.ui.main

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.smartai.assistant.R
import com.smartai.assistant.databinding.ActivityMainBinding
import com.smartai.assistant.utils.applySystemBarInsets

/**
 * Root aplikasi — host [NavHostFragment] + [com.google.android.material.bottomnavigation.BottomNavigationView].
 *
 * 4 tab (Beranda/Riwayat/Pengaturan/Profil) didefinisikan di `nav_graph_main.xml`
 * (lihat [HomeFragment], [HistoryFragment], [SettingsFragment], [ProfileFragment]).
 * Semuanya didaftarkan sebagai top-level destination lewat [AppBarConfiguration], jadi
 * Toolbar tidak pernah menampilkan tombol back saat berpindah tab — hanya judulnya yang
 * mengikuti `android:label` tiap destination.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        // Edge-to-edge: konten menggambar sampai ke tepi layar, bilah sistem transparan.
        // Wajib dipanggil SEBELUM setContentView. Warna ikon status bar diatur otomatis
        // mengikuti mode terang/gelap yang sedang aktif.
        enableEdgeToEdge()

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        // Toolbar turun di bawah status bar, bottom nav naik di atas navigation bar —
        // tanpa ini keduanya tertimpa bilah sistem pada Android 15+.
        binding.appBar.applySystemBarInsets(top = true)
        binding.bottomNav.applySystemBarInsets(bottom = true)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_main) as NavHostFragment
        val navController = navHostFragment.navController

        val appBarConfiguration = AppBarConfiguration(
            setOf(R.id.homeFragment, R.id.historyFragment, R.id.settingsFragment, R.id.profileFragment)
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNav.setupWithNavController(navController)
    }
}
