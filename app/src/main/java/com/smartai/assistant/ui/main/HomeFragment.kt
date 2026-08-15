package com.smartai.assistant.ui.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.smartai.assistant.R
import com.smartai.assistant.data.local.PreferenceManager
import com.smartai.assistant.databinding.FragmentHomeBinding
import com.smartai.assistant.ui.chat.ChatActivity
import com.smartai.assistant.ui.demo.ListActivity
import com.smartai.assistant.ui.navdemo.NavDemoMenuActivity
import java.util.UUID

/**
 * Tab "Beranda" — greeting card + CTA utama "Mulai Chat" + akses cepat ke
 * Tentang/Demo Intent/Demo Navigasi. Riwayat & Pengaturan sudah pindah ke
 * Bottom Navigation (lihat [MainActivity]), jadi tidak lagi tampil di sini.
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // EXPLICIT INTENT — kelas tujuan disebutkan langsung, data sesi lewat Intent extras
        binding.btnStartChat.setOnClickListener { startActivitySliding(newChatIntent()) }

        binding.btnIntentDemo.setOnClickListener {
            startActivitySliding(Intent(requireContext(), ListActivity::class.java))
        }
        binding.btnNavDemo.setOnClickListener {
            startActivitySliding(Intent(requireContext(), NavDemoMenuActivity::class.java))
        }

        // IMPLICIT INTENT — ACTION_VIEW: buka URL di browser mana saja
        binding.btnAbout.setOnClickListener {
            val uri = Uri.parse(getString(R.string.about_url))
            val intent = Intent(Intent.ACTION_VIEW, uri)
            startActivity(Intent.createChooser(intent, getString(R.string.chooser_open_url)))
        }
    }

    private fun newChatIntent() = Intent(requireContext(), ChatActivity::class.java).apply {
        // Nama pengguna diambil dari preferensi (diisi di SettingsActivity); kalau belum
        // pernah diisi, dipakai nama default dari strings.xml.
        val userName = PreferenceManager.getInstance(requireContext()).getUserName()
            ?: getString(R.string.default_user_name)

        putExtra(ChatActivity.EXTRA_USER_NAME, userName)                      // nama pengguna
        putExtra(ChatActivity.EXTRA_SESSION_ID, UUID.randomUUID().toString()) // ID sesi unik
    }

    private fun startActivitySliding(intent: Intent) {
        startActivity(intent)
        @Suppress("DEPRECATION")
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
