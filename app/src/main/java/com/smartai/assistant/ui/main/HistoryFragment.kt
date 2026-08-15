package com.smartai.assistant.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.smartai.assistant.R
import com.smartai.assistant.SmartAiApplication
import com.smartai.assistant.databinding.FragmentHistoryBinding
import com.smartai.assistant.ui.demo.SpacingItemDecoration
import com.smartai.assistant.ui.history.HistoryActivity
import com.smartai.assistant.ui.history.HistoryAdapter
import com.smartai.assistant.ui.history.HistoryViewModel

/**
 * Tab "Riwayat" — sebelumnya [com.smartai.assistant.ui.history.HistoryActivity],
 * kini destination Bottom Navigation di [MainActivity].
 *
 * Riwayat dimuat lewat [HistoryViewModel] yang mengubah `Flow` Room menjadi LiveData:
 * daftar ikut ter-update otomatis setiap ada pesan baru, tanpa perlu memuat ulang manual
 * saat tab dibuka.
 */
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: HistoryAdapter

    // ViewModel di-scope ke Fragment ini, dibuat lewat Factory dari AppContainer
    // agar ChatRepository (Room) bisa disuntikkan.
    private val viewModel: HistoryViewModel by viewModels {
        (requireActivity().application as SmartAiApplication).container.historyViewModelFactory()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeHistory()

        binding.btnDeleteAll.setOnClickListener { showDeleteConfirmation() }

        // HistoryActivity dipertahankan sebagai layar demo background task klasik
        // (AsyncTask & AsyncTaskLoader) — lihat [HistoryActivity] untuk penjelasannya.
        binding.btnBgTaskDemo.setOnClickListener {
            startActivity(Intent(requireContext(), HistoryActivity::class.java))
            @Suppress("DEPRECATION")
            requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        }
    }

    private fun setupRecyclerView() {
        adapter = HistoryAdapter()
        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = adapter

        // Jarak antar-kartu diberikan lewat ItemDecoration, bukan margin di item_history.xml,
        // supaya kartu paling atas/bawah tidak dapat spasi ganda.
        binding.rvHistory.addItemDecoration(
            SpacingItemDecoration(resources.getDimensionPixelSize(R.dimen.list_item_spacing))
        )
    }

    /**
     * Mengamati riwayat dari ViewModel.
     *
     * `viewLifecycleOwner` (bukan `this`) dipakai sebagai LifecycleOwner supaya observer
     * ikut dilepas saat View fragment dihancurkan — kalau memakai `this`, observer lama
     * tetap hidup dan menyentuh binding yang sudah `null` ketika tab dibuka kembali.
     */
    private fun observeHistory() {
        viewModel.history.observe(viewLifecycleOwner) { messages ->
            adapter.submitList(messages)

            // Empty state: bedakan "belum ada riwayat" dari "gagal memuat".
            binding.rvHistory.isVisible = messages.isNotEmpty()
            binding.tvEmptyHistory.isVisible = messages.isEmpty()

            // Tidak ada yang bisa dihapus saat riwayat kosong.
            binding.btnDeleteAll.isEnabled = messages.isNotEmpty()
        }
    }

    private fun showDeleteConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_all_title)
            .setMessage(R.string.delete_all_message)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                // Daftar akan mengosongkan dirinya sendiri lewat Flow Room —
                // tidak perlu memuat ulang manual di sini.
                viewModel.deleteAllHistory()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Adapter dilepas agar RecyclerView tidak menahan View yang sudah dihancurkan.
        binding.rvHistory.adapter = null
        _binding = null
    }
}
