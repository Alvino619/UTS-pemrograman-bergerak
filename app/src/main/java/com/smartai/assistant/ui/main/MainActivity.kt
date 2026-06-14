package com.smartai.assistant.ui.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.smartai.assistant.R
import com.smartai.assistant.databinding.ActivityMainBinding
import com.smartai.assistant.ui.chat.ChatActivity
import com.smartai.assistant.ui.history.HistoryActivity
import com.smartai.assistant.ui.settings.SettingsActivity
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        setupButtons()
    }

    private fun setupButtons() {

        // ════════════════════════════════════════════════════════════════════
        // A. EXPLICIT INTENT
        //    Kelas tujuan disebutkan secara langsung (bukan sistem yang memilih).
        //    Data sesi dikirim lewat Intent extras.
        // ════════════════════════════════════════════════════════════════════

        binding.btnStartChat.setOnClickListener {
            // EXPLICIT INTENT — tujuan pasti: ChatActivity
            // Dua extras dikirim: nama user & ID sesi yang baru dibuat
            val intent = Intent(this, ChatActivity::class.java).apply {
                putExtra(ChatActivity.EXTRA_USER_NAME,  "User")                       // nama pengguna
                putExtra(ChatActivity.EXTRA_SESSION_ID, UUID.randomUUID().toString()) // ID sesi unik
            }
            startActivity(intent)
        }

        binding.btnHistory.setOnClickListener {
            // EXPLICIT INTENT — buka HistoryActivity, tidak perlu extras
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        binding.btnSettings.setOnClickListener {
            // EXPLICIT INTENT — buka SettingsActivity, tidak perlu extras
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // ════════════════════════════════════════════════════════════════════
        // B. IMPLICIT INTENT
        //    Tidak menyebutkan kelas tujuan; Android memilih app yang mampu
        //    menangani aksi dan tipe data yang diminta.
        // ════════════════════════════════════════════════════════════════════

        binding.btnAbout.setOnClickListener {
            // IMPLICIT INTENT — ACTION_VIEW: buka URL di browser mana saja
            // Android akan menampilkan chooser jika ada > 1 browser terpasang
            val uri    = Uri.parse(getString(R.string.about_url))
            val intent = Intent(Intent.ACTION_VIEW, uri)
            startActivity(Intent.createChooser(intent, getString(R.string.chooser_open_url)))
        }
    }
}
