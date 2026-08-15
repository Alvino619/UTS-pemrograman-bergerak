package com.smartai.assistant.ui.demo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.smartai.assistant.R
import com.smartai.assistant.SmartAiApplication
import com.smartai.assistant.data.repository.ItemRepository
import com.smartai.assistant.databinding.ActivityDetailBinding
import kotlinx.coroutines.launch

/**
 * Menampilkan detail satu [DemoItem] lewat [DetailFragment].
 *
 * Bisa dibuka lewat dua jalur:
 * 1. EXPLICIT INTENT dari [ListActivity] — via [newIntent], membawa data
 *    lengkap (id, nama, deskripsi, tanggal) lewat Bundle. Bisa dibaca langsung
 *    (synchronous), tidak perlu query database.
 * 2. IMPLICIT INTENT (deep link) — ACTION_VIEW dengan URI
 *    `smartai://detail/{id}` (lihat AndroidManifest.xml). URI hanya membawa
 *    id; field lain di-query dari SQLite lewat [ItemRepository.getById]
 *    (operasi database -> harus lewat coroutine, lihat [resolveViaDeepLinkOrFallback]).
 */
class DetailActivity : AppCompatActivity() {

    companion object {
        private const val EXTRA_BUNDLE  = "com.smartai.assistant.ui.demo.EXTRA_BUNDLE"
        private const val KEY_ID        = "KEY_ID"
        private const val KEY_NAMA      = "KEY_NAMA"
        private const val KEY_DESKRIPSI = "KEY_DESKRIPSI"
        private const val KEY_TANGGAL   = "KEY_TANGGAL"

        /** Dipakai saat item yang dicari sudah tidak ada lagi (mis. sudah dihapus di ListActivity). */
        private val FALLBACK_ITEM = DemoItem(id = 0L, nama = "-", deskripsi = "", tanggal = "-")

        /**
         * Best practice: factory function agar caller ([ListActivity]) tidak perlu
         * tahu key-key extras yang dipakai DetailActivity — cukup kirim [item].
         */
        fun newIntent(context: Context, item: DemoItem): Intent {
            val bundle = Bundle().apply {
                putLong(KEY_ID, item.id)                   // Bundle.putLong — id (rowid SQLite)
                putString(KEY_NAMA, item.nama)              // Bundle.putString — nama
                putString(KEY_DESKRIPSI, item.deskripsi)    // Bundle.putString — deskripsi
                putString(KEY_TANGGAL, item.tanggal)        // Bundle.putString — tanggal
            }
            return Intent(context, DetailActivity::class.java).apply {
                putExtra(EXTRA_BUNDLE, bundle) // Intent + Bundle (bukan extras individual)
            }
        }
    }

    private lateinit var binding: ActivityDetailBinding
    private lateinit var itemRepository: ItemRepository
    private var currentItem: DemoItem = FALLBACK_ITEM

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        itemRepository = (application as SmartAiApplication).container.itemRepository

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnBagikan.setOnClickListener { shareItem(currentItem) }

        // 1) EXPLICIT INTENT -> data lengkap sudah ada di Bundle, tidak perlu ke database.
        val bundleItem = readBundleExtras()
        if (bundleItem != null) {
            showItem(bundleItem, savedInstanceState)
            return
        }

        // 2) Deep link / fallback -> perlu query SQLite (operasi IO), jadi lewat coroutine.
        lifecycleScope.launch {
            showItem(resolveViaDeepLinkOrFallback(), savedInstanceState)
        }
    }

    /** Baca Bundle extra yang dikirim [newIntent] dari ListActivity (EXPLICIT INTENT). */
    private fun readBundleExtras(): DemoItem? {
        val bundle = intent.getBundleExtra(EXTRA_BUNDLE) ?: return null
        // bundle.getString(...)/getLong(...) di sini setara dengan intent.getStringExtra(...)
        // andai tiap field dikirim langsung sebagai extras terpisah (tanpa Bundle).
        return DemoItem(
            id        = bundle.getLong(KEY_ID),
            nama      = bundle.getString(KEY_NAMA).orEmpty(),
            deskripsi = bundle.getString(KEY_DESKRIPSI).orEmpty(),
            tanggal   = bundle.getString(KEY_TANGGAL).orEmpty()
        )
    }

    /**
     * Dibuka via deep link (ACTION_VIEW smartai://detail/{id}) -> URI hanya membawa id,
     * field lain di-query dari SQLite lewat [ItemRepository.getById].
     */
    private suspend fun resolveViaDeepLinkOrFallback(): DemoItem {
        if (intent.action == Intent.ACTION_VIEW) {
            val deepLinkId = intent.data?.lastPathSegment?.toLongOrNull()
            if (deepLinkId != null) {
                itemRepository.getById(deepLinkId)?.let { return it }
            }
        }
        // Fallback, mis. Activity direstore tanpa Intent yang relevan, id tidak ditemukan,
        // atau item sudah dihapus dari ListActivity.
        return itemRepository.getAll().firstOrNull() ?: FALLBACK_ITEM
    }

    private fun showItem(item: DemoItem, savedInstanceState: Bundle?) {
        currentItem = item
        supportActionBar?.subtitle = item.nama

        if (savedInstanceState == null) {
            // D. FRAGMENT + BUNDLE — kirim data ke Fragment lewat arguments,
            // bukan constructor (lihat penjelasan di DetailFragment.newInstance).
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DetailFragment.newInstance(item))
                .commit()
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // B. IMPLICIT INTENT — ACTION_SEND untuk membagikan detail item.
    //    Tidak ada kelas tujuan yang disebutkan; Android menampilkan chooser
    //    berisi semua app yang mendukung berbagi teks.
    // ════════════════════════════════════════════════════════════════════════
    private fun shareItem(item: DemoItem) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, getString(R.string.share_item_text, item.nama, item.deskripsi))
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)))
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    /** Slide-in dari kiri / slide-out ke kanan saat kembali ke ListActivity. */
    override fun finish() {
        super.finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right)
    }
}
