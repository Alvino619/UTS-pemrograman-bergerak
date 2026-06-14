package com.smartai.assistant.ui.settings

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.smartai.assistant.R
import com.smartai.assistant.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupLanguageDropdown()
        setupDarkModeSwitch()

        // ── B. IMPLICIT INTENT — tombol Bagikan Aplikasi ─────────────────────
        binding.btnShare.setOnClickListener { shareApp() }
    }

    private fun setupLanguageDropdown() {
        val languages = resources.getStringArray(R.array.languages)
        val adapter = ArrayAdapter(this, R.layout.list_item_dropdown, languages)
        binding.actvLanguage.setAdapter(adapter)
        binding.actvLanguage.setText(languages[0], false)
    }

    private fun setupDarkModeSwitch() {
        val isNightMode = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
        binding.switchDarkMode.isChecked = isNightMode

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            )
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // B. IMPLICIT INTENT — ACTION_SEND untuk berbagi teks promosi aplikasi
    //    Android memilih app yang bisa menangani aksi ini (tidak ada kelas tujuan
    //    yang disebutkan); createChooser memastikan dialog pemilihan selalu muncul.
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Membagikan teks promosi aplikasi menggunakan Implicit Intent ACTION_SEND.
     * Sistem menampilkan dialog chooser berisi semua app yang mendukung berbagi teks
     * (WhatsApp, Telegram, Gmail, SMS, dll.) — kita tidak menentukan kelas tujuan.
     */
    private fun shareApp() {
        // Buat Implicit Intent: aksi = ACTION_SEND, tipe data = text/plain
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"                                               // filter untuk teks
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_subject)) // subjek (email)
            putExtra(Intent.EXTRA_TEXT,    getString(R.string.share_text))    // isi pesan promosi
        }
        // createChooser memunculkan dialog setiap kali (tidak "remember" pilihan user)
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)))
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
