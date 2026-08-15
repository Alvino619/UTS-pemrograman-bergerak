package com.smartai.assistant.ui.demo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.smartai.assistant.databinding.FragmentDetailBinding

/**
 * Menampilkan field id/nama/deskripsi/tanggal sebuah [DemoItem].
 *
 * Data diterima lewat [arguments] Bundle — bukan constructor — supaya Fragment
 * tetap punya constructor kosong (dibutuhkan saat Android merekonstruksi
 * Fragment secara otomatis, mis. setelah rotasi layar).
 */
class DetailFragment : Fragment() {

    companion object {
        private const val ARG_ID        = "ARG_ID"
        private const val ARG_NAMA      = "ARG_NAMA"
        private const val ARG_DESKRIPSI = "ARG_DESKRIPSI"
        private const val ARG_TANGGAL   = "ARG_TANGGAL"

        /** Factory pattern: bungkus data ke [arguments] sebelum Fragment dipasang. */
        fun newInstance(item: DemoItem): DetailFragment = DetailFragment().apply {
            arguments = Bundle().apply {
                putLong(ARG_ID, item.id)
                putString(ARG_NAMA, item.nama)
                putString(ARG_DESKRIPSI, item.deskripsi)
                putString(ARG_TANGGAL, item.tanggal)
            }
        }
    }

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // requireArguments() melempar exception jika Fragment dipasang tanpa
        // newInstance() (menandakan bug pemanggil) — lebih aman daripada
        // arguments?.getString() yang diam-diam mengembalikan null.
        val args = requireArguments()
        binding.tvId.text        = args.getLong(ARG_ID).toString()
        binding.tvNama.text      = args.getString(ARG_NAMA)
        binding.tvDeskripsi.text = args.getString(ARG_DESKRIPSI)
        binding.tvTanggal.text   = args.getString(ARG_TANGGAL)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
