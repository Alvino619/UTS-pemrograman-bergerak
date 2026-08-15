package com.smartai.assistant.ui.navdemo

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.smartai.assistant.R
import com.smartai.assistant.databinding.ActivityNavDemoMenuBinding

/**
 * Pintu masuk demo Material Design navigation: pilih [BottomNavDemoActivity] atau
 * [DrawerDemoActivity] — dua pola navigasi utama yang biasa dipakai bergantian, bukan
 * bersamaan, sehingga masing-masing didemokan sebagai layar terpisah.
 */
class NavDemoMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNavDemoMenuBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNavDemoMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnBottomNavDemo.setOnClickListener {
            startActivitySliding(Intent(this, BottomNavDemoActivity::class.java))
        }
        binding.btnDrawerDemo.setOnClickListener {
            startActivitySliding(Intent(this, DrawerDemoActivity::class.java))
        }
    }

    private fun startActivitySliding(intent: Intent) {
        startActivity(intent)
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    /** Slide-in dari kiri / slide-out ke kanan saat kembali ke MainActivity. */
    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
