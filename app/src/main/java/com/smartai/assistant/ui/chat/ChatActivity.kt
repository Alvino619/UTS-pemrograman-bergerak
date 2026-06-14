package com.smartai.assistant.ui.chat

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.ContextMenu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.smartai.assistant.R
import com.smartai.assistant.SmartAiApplication
import com.smartai.assistant.databinding.ActivityChatBinding
import com.smartai.assistant.domain.model.Message
import java.util.Locale

/**
 * Layar percakapan utama aplikasi SmartAI Assistant.
 *
 * Menerima dua extras dari [com.smartai.assistant.ui.main.MainActivity]:
 * - [EXTRA_USER_NAME]  → nama pengguna ditampilkan di subtitle Toolbar.
 * - [EXTRA_SESSION_ID] → ID sesi digunakan sebagai kunci Room untuk memisahkan riwayat.
 *
 * Arsitektur:
 * - [ChatViewModel] mengelola state (pesan, typing indicator) dan logika bisnis.
 * - [ChatAdapter] merender daftar pesan menggunakan dua ViewType (user/AI).
 * - [ChatActivity] hanya mengobservasi LiveData dan memperbarui UI.
 */
class ChatActivity : AppCompatActivity() {

    companion object {
        /** Key untuk Explicit Intent extra: nama pengguna. */
        const val EXTRA_USER_NAME  = "USER_NAME"
        /** Key untuk Explicit Intent extra: ID sesi percakapan (UUID). */
        const val EXTRA_SESSION_ID = "SESSION_ID"

        private const val MENU_SHARE = 1
        private const val MENU_COPY  = 2
    }

    private lateinit var binding:    ActivityChatBinding
    private lateinit var viewModel:  ChatViewModel
    private lateinit var adapter:    ChatAdapter

    /** Teks pesan AI yang sedang di-long-press; diisi adapter → dibaca context menu. */
    private var selectedMessage: String = ""

    /** Session ID saat ini — diset di [readIntentExtras] sebelum ViewModel dibuat. */
    private var sessionId: String = ""

    // IMPLICIT INTENT — RecognizerIntent memilih app ASR yang terpasang di perangkat.
    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull() ?: return@registerForActivityResult
            binding.etInput.setText(spokenText)
            binding.etInput.setSelection(spokenText.length)
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // Lifecycle
    // ════════════════════════════════════════════════════════════════════════

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // 1. Baca extras sebelum ViewModel dibuat (sessionId dibutuhkan Factory)
        readIntentExtras()

        // 2. Buat ViewModel via Factory yang diinjeksikan dari AppContainer
        val container = (application as SmartAiApplication).container
        viewModel = ViewModelProvider(
            this,
            container.chatViewModelFactory(sessionId)
        )[ChatViewModel::class.java]

        // 3. Setup komponen UI
        setupRecyclerView()
        setupInputArea()
        setupContextMenu()

        // 4. Observasi LiveData dari ViewModel
        setupObservers()
    }

    // ════════════════════════════════════════════════════════════════════════
    // A. EXPLICIT INTENT — terima & tampilkan data dari Intent extras
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Membaca data yang dikirim via `putExtra()` dari MainActivity.
     * USER_NAME dan SESSION_ID ditampilkan di subtitle Toolbar.
     */
    private fun readIntentExtras() {
        val userName = intent.getStringExtra(EXTRA_USER_NAME) ?: "User"
        sessionId    = intent.getStringExtra(EXTRA_SESSION_ID) ?: java.util.UUID.randomUUID().toString()

        supportActionBar?.subtitle =
            getString(R.string.chat_subtitle, userName, sessionId.take(8))
    }

    // ════════════════════════════════════════════════════════════════════════
    // Setup RecyclerView & Adapter
    // ════════════════════════════════════════════════════════════════════════

    private fun setupRecyclerView() {
        adapter = ChatAdapter { message ->
            // Long-press pada pesan AI: simpan teks lalu buka context menu
            selectedMessage = message.text
            openContextMenu(binding.rvChat)
        }

        val layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true  // pesan terbaru di bawah
        }

        binding.rvChat.adapter      = adapter
        binding.rvChat.layoutManager = layoutManager
        registerForContextMenu(binding.rvChat)
    }

    // ════════════════════════════════════════════════════════════════════════
    // Setup Input Area
    // ════════════════════════════════════════════════════════════════════════

    private fun setupInputArea() {
        binding.btnSend.setOnClickListener {
            val text = binding.etInput.text?.toString() ?: return@setOnClickListener
            if (text.isNotBlank()) {
                viewModel.sendMessage(text)
                binding.etInput.setText("")
            }
        }

        binding.btnMic.setOnClickListener { launchSpeechInput() }
    }

    // ════════════════════════════════════════════════════════════════════════
    // B. IMPLICIT INTENT — context menu & sharing dari pesan AI
    // ════════════════════════════════════════════════════════════════════════

    private fun setupContextMenu() {
        // registerForContextMenu sudah dipanggil di setupRecyclerView
        // Long-press pada item adapter otomatis memanggil openContextMenu
    }

    /** Android memanggil ini untuk membangun isi context menu. */
    override fun onCreateContextMenu(
        menu:     ContextMenu,
        v:        View,
        menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menu.setHeaderTitle(R.string.ctx_menu_title)
        menu.add(0, MENU_SHARE, 0, R.string.ctx_share)
        menu.add(0, MENU_COPY,  1, R.string.ctx_copy)
    }

    /** Android memanggil ini ketika user memilih item dari context menu. */
    override fun onContextItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        MENU_SHARE -> { shareMessage(selectedMessage); true }
        MENU_COPY  -> { copyToClipboard(selectedMessage); true }
        else       -> super.onContextItemSelected(item)
    }

    /**
     * IMPLICIT INTENT — ACTION_SEND untuk berbagi teks pesan AI.
     * Sistem menampilkan chooser; pengguna memilih WhatsApp, Telegram, Gmail, dll.
     */
    private fun shareMessage(text: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)))
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("AI Message", text))
        Toast.makeText(this, R.string.toast_copied, Toast.LENGTH_SHORT).show()
    }

    /** IMPLICIT INTENT — speech recognition; ACTION_RECOGNIZE_SPEECH. */
    private fun launchSpeechInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_input_hint))
        }
        speechLauncher.launch(intent)
    }

    // ════════════════════════════════════════════════════════════════════════
    // Observers
    // ════════════════════════════════════════════════════════════════════════

    private fun setupObservers() {
        // Observe daftar pesan — Room Flow memancarkan update otomatis
        viewModel.messages.observe(this) { messages: List<Message> ->
            adapter.submitList(messages) {
                // Auto-scroll ke pesan terbaru setelah list diupdate
                if (messages.isNotEmpty()) {
                    binding.rvChat.smoothScrollToPosition(messages.size - 1)
                }
            }
        }

        // Observe typing indicator — tampilkan/sembunyikan saat AI memproses
        viewModel.isTyping.observe(this) { isTyping: Boolean ->
            binding.layoutTyping.isVisible = isTyping
            if (isTyping) {
                // Scroll ke bawah agar typing indicator terlihat
                binding.rvChat.post {
                    binding.rvChat.smoothScrollToPosition(adapter.itemCount.coerceAtLeast(0))
                }
            }
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // Navigation
    // ════════════════════════════════════════════════════════════════════════

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
