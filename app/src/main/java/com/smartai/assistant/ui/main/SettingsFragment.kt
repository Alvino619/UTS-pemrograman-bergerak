package com.smartai.assistant.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.smartai.assistant.R
import com.smartai.assistant.databinding.FragmentSettingsBinding

/**
 * Tab "Pengaturan" — sebelumnya [com.smartai.assistant.ui.settings.SettingsActivity],
 * kini destination Bottom Navigation di [MainActivity].
 */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupLanguageDropdown()
        setupDarkModeSwitch()

        // IMPLICIT INTENT — tombol Bagikan Aplikasi
        binding.btnShare.setOnClickListener { shareApp() }
    }

    private fun setupLanguageDropdown() {
        val languages = resources.getStringArray(R.array.languages)
        val adapter = ArrayAdapter(requireContext(), R.layout.list_item_dropdown, languages)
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

    /**
     * IMPLICIT INTENT — ACTION_SEND untuk berbagi teks promosi aplikasi.
     * Android memilih app yang bisa menangani aksi ini; createChooser memastikan
     * dialog pemilihan selalu muncul.
     */
    private fun shareApp() {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_subject))
            putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text))
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
