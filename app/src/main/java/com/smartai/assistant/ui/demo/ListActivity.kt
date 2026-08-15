package com.smartai.assistant.ui.demo

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Canvas
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.smartai.assistant.R
import com.smartai.assistant.SmartAiApplication
import com.smartai.assistant.databinding.ActivityListBinding
import com.smartai.assistant.databinding.DialogItemFormBinding
import com.smartai.assistant.receiver.SyncCompleteReceiver
import com.smartai.assistant.utils.NetworkUtils
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Menampilkan daftar [DemoItem]. Semua state (data, loading, error) dikelola oleh
 * [ListViewModel] lewat LiveData — Activity ini hanya `observe()` dan meneruskan aksi
 * user (tambah/edit/hapus/muat-dari-server), tidak menyimpan/mengubah data secara langsung.
 * Ini membuat data bertahan otomatis saat rotasi layar (ViewModel survive configuration
 * changes) tanpa perlu query ulang manual di [onCreate].
 *
 * CRUD (lihat [ListViewModel]):
 * - CREATE: FAB "+" -> [showItemFormDialog] mode tambah -> `viewModel.addItem`
 * - READ:   observe `viewModel.items` -> `adapter.submitList`
 * - UPDATE: tombol Edit item -> [showItemFormDialog] mode edit -> `viewModel.updateItem`
 * - DELETE: swipe atau tombol Hapus -> `viewModel.deleteItem`
 *
 * Fitur RecyclerView (lihat juga [DemoItemAdapter], [SpacingItemDecoration]):
 * toggle Linear/Grid layout, swipe-to-delete via ItemTouchHelper, empty state.
 *
 * REST API (opsional, lihat [ListViewModel]): menu toolbar "Muat dari Server" menarik
 * data contoh dari JSONPlaceholder lalu menyimpannya ke SQLite lokal; setiap
 * create/update/delete lokal juga direplikasi ke server di background (best-effort —
 * gagal/offline tidak membatalkan perubahan lokal, lihat [NetworkUtils]).
 */
class ListActivity : AppCompatActivity() {

    companion object {
        private const val GRID_SPAN_COUNT = 2
        private val DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }

    private lateinit var binding: ActivityListBinding
    private lateinit var adapter: DemoItemAdapter
    private var isGridLayout = false

    /**
     * Penerima broadcast kustom [SyncCompleteReceiver.ACTION_SYNC_COMPLETE] — didaftarkan
     * **dinamis** di [onResume], dilepas di [onPause]. Registrasi statis lewat Manifest
     * tidak dipakai karena hasilnya hanya berupa Snackbar: percuma membangunkan aplikasi
     * untuk menampilkan pesan di layar yang tidak terlihat.
     */
    private val syncCompleteReceiver = SyncCompleteReceiver { itemCount ->
        val message = if (itemCount > 0) {
            getString(R.string.sync_complete_count, itemCount)
        } else {
            getString(R.string.sync_complete)
        }
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    // by viewModels{}: delegate lazy bawaan Activity-KTX — ViewModel dibuat sekali (lewat
    // ListViewModelFactory karena punya constructor dengan parameter) dan bertahan selama
    // Activity ini hidup, termasuk melewati rotasi layar.
    private val viewModel: ListViewModel by viewModels {
        (application as SmartAiApplication).container.listViewModelFactory()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupRecyclerView()
        setupSwipeToDelete()
        setupObservers()
        binding.fabAddItem.setOnClickListener { showItemFormDialog(existing = null) }

        // Tidak ada pemanggilan viewModel.loadItems() di sini secara sengaja — ListViewModel
        // sudah memuat data sekali lewat init{} saat pertama dibuat. Rotasi layar hanya
        // membuat ulang Activity ini (dan observer-nya), bukan ViewModel-nya, jadi
        // observer di bawah langsung menerima nilai [items] terakhir tanpa query ulang.
    }

    /** Registrasi dinamis receiver broadcast kustom — berpasangan dengan [onPause]. */
    override fun onResume() {
        super.onResume()
        syncCompleteReceiver.register(this)
    }

    /** Wajib dilepas agar Activity tidak tertahan di memori (IntentReceiverLeaked). */
    override fun onPause() {
        syncCompleteReceiver.unregister(this)
        super.onPause()
    }

    /** Observasi seluruh state [ListViewModel]: data, loading, error, dan hasil sync REST. */
    private fun setupObservers() {
        viewModel.items.observe(this) { items ->
            adapter.submitList(items)
            binding.tvEmpty.isVisible = items.isEmpty()
        }
        viewModel.isLoading.observe(this) { updateProgressVisibility() }
        viewModel.isSyncing.observe(this) { updateProgressVisibility() }

        viewModel.errorMessage.observe(this) { message ->
            if (message != null) Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
        }
        viewModel.syncMessage.observe(this) { message ->
            if (message != null) Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
        }

        // CUSTOM BROADCAST — sinkronisasi selesai.
        // Pengiriman ada di Activity (bukan ViewModel) karena sendBroadcast() butuh Context.
        // Pada materi Service berikutnya, pengirimnya berpindah ke SyncService dan
        // SyncCompleteReceiver di sini tetap menangkapnya tanpa perubahan.
        viewModel.syncCompletedCount.observe(this) { count ->
            if (count == null) return@observe
            sendBroadcast(SyncCompleteReceiver.newIntent(this, count))
            viewModel.onSyncCompletedHandled()
        }
    }

    /** ProgressBar tunggal dipakai untuk dua proses berbeda: load lokal & sync REST. */
    private fun updateProgressVisibility() {
        binding.progressSync.isVisible =
            viewModel.isLoading.value == true || viewModel.isSyncing.value == true
    }

    private fun hasInternet(): Boolean = NetworkUtils.isNetworkAvailable(this)

    // ════════════════════════════════════════════════════════════════════════
    // RecyclerView — LayoutManager, Adapter, ItemDecoration
    // ════════════════════════════════════════════════════════════════════════
    private fun setupRecyclerView() {
        adapter = DemoItemAdapter(
            onItemClick   = { item -> openDetail(item) },
            onEditClick   = { item -> showItemFormDialog(existing = item) },
            onDeleteClick = { item -> deleteItem(item) }
        )

        binding.rvList.layoutManager = LinearLayoutManager(this)
        binding.rvList.adapter = adapter
        binding.rvList.addItemDecoration(
            SpacingItemDecoration(resources.getDimensionPixelSize(R.dimen.list_item_spacing))
        )
    }

    // ════════════════════════════════════════════════════════════════════════
    // Menu toolbar — toggle LinearLayoutManager <-> GridLayoutManager (2 kolom) & sync server
    // ════════════════════════════════════════════════════════════════════════
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_list, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        R.id.action_toggle_layout -> {
            toggleLayoutManager(item)
            true
        }
        R.id.action_fetch_server -> {
            // GET items dari REST API (Retrofit); hasilnya otomatis muncul di list lewat
            // observer viewModel.items begitu ListViewModel selesai menyimpannya ke SQLite.
            viewModel.fetchFromServer(hasInternet())
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    private fun toggleLayoutManager(menuItem: MenuItem) {
        isGridLayout = !isGridLayout
        binding.rvList.layoutManager =
            if (isGridLayout) GridLayoutManager(this, GRID_SPAN_COUNT) else LinearLayoutManager(this)
        menuItem.setIcon(if (isGridLayout) R.drawable.ic_view_list else R.drawable.ic_grid_view)
    }

    // ════════════════════════════════════════════════════════════════════════
    // Swipe-to-delete via ItemTouchHelper
    // ════════════════════════════════════════════════════════════════════════
    private fun setupSwipeToDelete() {
        val callback = object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false // tidak mendukung drag-to-reorder, hanya swipe

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val item = adapter.currentList[viewHolder.bindingAdapterPosition]
                deleteItem(item)
            }

            /** Latar merah + ikon hapus mengikuti arah swipe, jadi user tahu aksinya = hapus. */
            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                val background = ColorDrawable(ContextCompat.getColor(this@ListActivity, R.color.error))
                val icon = ContextCompat.getDrawable(this@ListActivity, R.drawable.ic_delete)?.apply {
                    setTint(ContextCompat.getColor(this@ListActivity, R.color.on_error))
                }
                val margin = icon?.let { (itemView.height - it.intrinsicHeight) / 2 } ?: 0
                val iconTop = itemView.top + margin
                val iconBottom = iconTop + (icon?.intrinsicHeight ?: 0)

                when {
                    dX > 0 -> { // swipe ke kanan
                        background.setBounds(itemView.left, itemView.top, itemView.left + dX.toInt(), itemView.bottom)
                        icon?.setBounds(
                            itemView.left + margin, iconTop,
                            itemView.left + margin + icon.intrinsicWidth, iconBottom
                        )
                    }
                    dX < 0 -> { // swipe ke kiri
                        background.setBounds(itemView.right + dX.toInt(), itemView.top, itemView.right, itemView.bottom)
                        icon?.setBounds(
                            itemView.right - margin - icon.intrinsicWidth, iconTop,
                            itemView.right - margin, iconBottom
                        )
                    }
                    else -> background.setBounds(0, 0, 0, 0)
                }
                background.draw(c)
                icon?.draw(c)

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.rvList)
    }

    /** DELETE — viewModel.deleteItem(); [ListViewModel.items] memperbarui list secara otomatis. */
    private fun deleteItem(item: DemoItem) {
        viewModel.deleteItem(item, hasInternet())
        Snackbar.make(binding.root, getString(R.string.item_deleted, item.nama), Snackbar.LENGTH_SHORT).show()
    }

    // ════════════════════════════════════════════════════════════════════════
    // CREATE & UPDATE — satu dialog dipakai untuk keduanya.
    // [existing] == null -> mode tambah (INSERT); != null -> mode edit (UPDATE).
    // ════════════════════════════════════════════════════════════════════════
    private fun showItemFormDialog(existing: DemoItem?) {
        val formBinding = DialogItemFormBinding.inflate(LayoutInflater.from(this))
        val today = DATE_FORMAT.format(Calendar.getInstance().time)

        formBinding.etNama.setText(existing?.nama.orEmpty())
        formBinding.etDeskripsi.setText(existing?.deskripsi.orEmpty())
        formBinding.etTanggal.setText(existing?.tanggal ?: today)
        formBinding.etTanggal.setOnClickListener {
            showDatePicker(formBinding.etTanggal.text.toString()) { picked ->
                formBinding.etTanggal.setText(picked)
            }
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(if (existing == null) R.string.dialog_add_title else R.string.dialog_edit_title)
            .setView(formBinding.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.btn_simpan) { _, _ -> saveItem(existing, formBinding) }
            .show()
    }

    private fun showDatePicker(currentValue: String, onPicked: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        runCatching { DATE_FORMAT.parse(currentValue) }.getOrNull()?.let { calendar.time = it }

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
                onPicked(DATE_FORMAT.format(picked.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    /** CREATE/UPDATE — viewModel.addItem()/updateItem(); [ListViewModel.items] refresh otomatis. */
    private fun saveItem(existing: DemoItem?, formBinding: DialogItemFormBinding) {
        val nama = formBinding.etNama.text?.toString()?.trim().orEmpty()
        if (nama.isEmpty()) {
            formBinding.tilNama.error = getString(R.string.error_nama_required)
            return
        }

        val item = DemoItem(
            id        = existing?.id ?: 0L,
            nama      = nama,
            deskripsi = formBinding.etDeskripsi.text?.toString()?.trim().orEmpty(),
            tanggal   = formBinding.etTanggal.text?.toString().orEmpty()
        )

        if (existing == null) viewModel.addItem(item, hasInternet()) else viewModel.updateItem(item, hasInternet())
        Snackbar.make(binding.root, getString(R.string.item_saved, item.nama), Snackbar.LENGTH_SHORT).show()
    }

    // ════════════════════════════════════════════════════════════════════════
    // A. EXPLICIT INTENT — buka DetailActivity, data dikirim lewat Bundle
    //    (lihat DetailActivity.newIntent)
    // ════════════════════════════════════════════════════════════════════════
    private fun openDetail(item: DemoItem) {
        startActivitySliding(DetailActivity.newIntent(this, item))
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
