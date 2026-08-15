package com.smartai.assistant.ui.chat

import android.Manifest
import android.animation.ObjectAnimator
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.os.Bundle
import android.speech.RecognizerIntent
import android.view.ContextMenu
import androidx.activity.enableEdgeToEdge
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.color.MaterialColors
import com.google.android.material.snackbar.Snackbar
import com.smartai.assistant.R
import com.smartai.assistant.SmartAiApplication
import com.smartai.assistant.databinding.ActivityChatBinding
import com.smartai.assistant.domain.model.Message
import com.smartai.assistant.receiver.NetworkChangeReceiver
import com.smartai.assistant.utils.applySystemBarInsets
import timber.log.Timber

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

    /** Animator titik typing indicator — aktif selama [ChatViewModel.isTyping] true. */
    private var typingDotAnimators: List<ObjectAnimator> = emptyList()

    /** True selama dialog speech-to-text sistem terbuka — dipakai untuk visual feedback mic merah. */
    private var isListening = false

    /**
     * Status koneksi pada emisi sebelumnya — dipakai membedakan "memang sedang offline"
     * dari "baru saja kembali online", supaya Toast pemulihan koneksi tidak muncul
     * saat layar pertama kali dibuka dalam keadaan online.
     */
    private var wasOffline = false

    /**
     * BroadcastReceiver perubahan koneksi — didaftarkan **dinamis** di [onResume]
     * dan dilepas di [onPause]. Lambda-nya berjalan di main thread, tapi tetap tidak
     * menyentuh View secara langsung: statusnya diteruskan ke ViewModel supaya banner
     * bertahan melewati rotasi layar.
     */
    private val networkChangeReceiver = NetworkChangeReceiver { isAvailable, connectionType ->
        Timber.d("Broadcast koneksi diterima: tersedia=%s (%s)", isAvailable, connectionType)
        onNetworkStateChanged()
    }

    /** ID pesan terakhir yang sudah diumumkan ke TalkBack — cegah duplikasi announceForAccessibility. */
    private var lastAnnouncedMessageId: String? = null
    private var isFirstMessagesLoad = true

    // IMPLICIT INTENT — RecognizerIntent memilih app ASR yang terpasang di perangkat.
    // Hasil speech-to-text otomatis dikirim ke ChatViewModel via sendMessage().
    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        setMicListening(false)
        if (result.resultCode == RESULT_OK) {
            result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.let { spokenText -> sendMessage(spokenText) }
        }
    }

    // Runtime permission RECORD_AUDIO — diminta tepat sebelum membuka speech recognizer.
    private val recordAudioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchSpeechInput()
        } else {
            Toast.makeText(this, R.string.permission_mic_denied, Toast.LENGTH_SHORT).show()
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // Lifecycle
    // ════════════════════════════════════════════════════════════════════════

    override fun onCreate(savedInstanceState: Bundle?) {
        // Edge-to-edge — harus dipanggil sebelum setContentView.
        enableEdgeToEdge()

        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Toolbar turun di bawah status bar; baris input naik di atas navigation bar
        // DAN di atas keyboard saat mengetik (ime = true).
        binding.appBar.applySystemBarInsets(top = true)
        binding.layoutInput.applySystemBarInsets(bottom = true, ime = true)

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

    /**
     * REGISTRASI DINAMIS — [NetworkChangeReceiver] hanya aktif selama layar ini terlihat.
     *
     * Dipasang di [onResume] dan dilepas di [onPause] (pasangan wajib): receiver yang
     * lupa dilepas menahan Activity di memori dan memicu `IntentReceiverLeaked`.
     *
     * `CONNECTIVITY_ACTION` bukan broadcast sticky, jadi status koneksi juga dibaca ulang
     * sekali di sini agar banner langsung benar begitu layar kembali tampil — misalnya
     * setelah pengguna mengubah mode pesawat dari panel notifikasi.
     */
    override fun onResume() {
        super.onResume()
        networkChangeReceiver.register(this)
        viewModel.refreshConnectionStatus()
    }

    /** Melepas receiver saat layar tidak lagi di depan — mencegah memory leak. */
    override fun onPause() {
        networkChangeReceiver.unregister(this)
        super.onPause()
    }

    /**
     * Titik masuk pembaruan status koneksi dari luar Activity — dipanggil
     * [networkChangeReceiver] setiap kali sistem menyiarkan perubahan konektivitas.
     *
     * Receiver sendiri tidak pernah menyentuh View; ia hanya melaporkan status,
     * dan ViewModel yang memutuskan nilai [ChatViewModel.connectionState] berikutnya.
     */
    fun onNetworkStateChanged() {
        viewModel.refreshConnectionStatus()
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
        binding.rvChat.layoutAnimation =
            AnimationUtils.loadLayoutAnimation(this, R.anim.layout_animation_from_bottom)
        registerForContextMenu(binding.rvChat)
    }

    // ════════════════════════════════════════════════════════════════════════
    // Setup Input Area
    // ════════════════════════════════════════════════════════════════════════

    private fun setupInputArea() {
        binding.btnSend.setOnClickListener {
            sendMessage(binding.etInput.text?.toString().orEmpty())
        }

        binding.btnMic.setOnClickListener { toggleVoiceInput() }
    }

    /** Mengirim teks (dari keyboard atau hasil speech-to-text) ke [ChatViewModel]. */
    private fun sendMessage(text: String) {
        if (text.isBlank()) return
        viewModel.sendMessage(text)
        binding.etInput.setText("")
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

    // ════════════════════════════════════════════════════════════════════════
    // A. VOICE INPUT — permission RECORD_AUDIO + speech recognition (id-ID)
    // ════════════════════════════════════════════════════════════════════════

    /** Dipanggil saat btn_mic ditekan: cek izin RECORD_AUDIO dulu, baru buka speech recognizer. */
    private fun toggleVoiceInput() {
        if (isListening) return // dialog speech recognizer sistem sedang terbuka

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            launchSpeechInput()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    /** IMPLICIT INTENT — speech recognition; ACTION_RECOGNIZE_SPEECH dalam Bahasa Indonesia. */
    private fun launchSpeechInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_input_hint))
        }

        if (intent.resolveActivity(packageManager) == null) {
            Toast.makeText(this, R.string.speech_not_available, Toast.LENGTH_SHORT).show()
            return
        }

        setMicListening(true)
        speechLauncher.launch(intent)
    }

    /** Visual feedback: tint icon mic jadi merah (colorError) selama listening, contentDescription ikut berubah. */
    private fun setMicListening(active: Boolean) {
        isListening = active
        val colorAttr = if (active) {
            com.google.android.material.R.attr.colorError
        } else {
            com.google.android.material.R.attr.colorPrimary
        }
        binding.btnMic.imageTintList =
            ColorStateList.valueOf(MaterialColors.getColor(binding.btnMic, colorAttr))
        binding.btnMic.contentDescription =
            getString(if (active) R.string.cd_mic_button_listening else R.string.cd_mic_button)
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
            // Replay layout animation (slide_up + fade_in) untuk item yang baru muncul
            binding.rvChat.scheduleLayoutAnimation()

            // C. SCREEN READER — umumkan ke TalkBack saat pesan AI baru diterima
            // (dilewati untuk batch pertama agar riwayat lama tidak diumumkan ulang saat layar dibuka).
            val lastMessage = messages.lastOrNull()
            if (lastMessage != null && lastMessage.id != lastAnnouncedMessageId) {
                if (!isFirstMessagesLoad && !lastMessage.isFromUser) {
                    binding.rvChat.announceForAccessibility(
                        getString(R.string.announce_new_ai_message, lastMessage.text)
                    )
                }
                lastAnnouncedMessageId = lastMessage.id
            }
            isFirstMessagesLoad = false
        }

        // Observe status koneksi — banner offline muncul/hilang otomatis
        setupNetworkBanner()

        // Observe typing indicator — tampilkan/sembunyikan saat AI memproses
        viewModel.isTyping.observe(this) { isTyping: Boolean ->
            binding.layoutTyping.isVisible = isTyping
            if (isTyping) {
                startTypingDotsAnimation()
                // Scroll ke bawah agar typing indicator terlihat
                binding.rvChat.post {
                    binding.rvChat.smoothScrollToPosition(adapter.itemCount.coerceAtLeast(0))
                }
            } else {
                stopTypingDotsAnimation()
            }
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // Indikator koneksi — banner "Mode Offline" di bawah Toolbar
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Menghubungkan [ChatViewModel.connectionState] ke banner offline.
     *
     * Banner muncul saat `isOnline == false` dan hilang sendiri begitu koneksi kembali;
     * transisi offline → online juga ditandai Toast berisi jenis koneksi
     * ("WiFi"/"Seluler") dari [com.smartai.assistant.utils.NetworkUtils.getConnectionType].
     *
     * Ditambah observer [ChatViewModel.networkNotice] untuk menampilkan alasan sebuah
     * request dibatalkan (pesan [com.smartai.assistant.data.repository.ChatRepository.MESSAGE_NO_CONNECTION]).
     */
    private fun setupNetworkBanner() {
        viewModel.connectionState.observe(this) { state ->
            binding.tvOfflineBanner.isVisible = !state.isOnline

            // Beri tahu sekali saat koneksi baru saja pulih (bukan saat pertama kali dibuka)
            if (state.isOnline && wasOffline) {
                Toast.makeText(
                    this,
                    getString(R.string.toast_back_online, state.type),
                    Toast.LENGTH_SHORT
                ).show()
            }
            wasOffline = !state.isOnline
        }

        // Pesan sekali-tampil: "Tidak ada koneksi internet. SmartAI tetap bisa menjawab…"
        viewModel.networkNotice.observe(this) { notice ->
            if (notice.isNullOrBlank()) return@observe
            Snackbar.make(binding.root, notice, Snackbar.LENGTH_LONG).show()
            viewModel.onNoticeShown()
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // Typing indicator — 3 titik berkedip bergiliran
    // ════════════════════════════════════════════════════════════════════════

    private fun startTypingDotsAnimation() {
        if (typingDotAnimators.isNotEmpty()) return
        val dots = listOf(binding.dot1, binding.dot2, binding.dot3)
        typingDotAnimators = dots.mapIndexed { index, dot ->
            ObjectAnimator.ofFloat(dot, View.ALPHA, 0.3f, 1f).apply {
                duration = 400
                startDelay = index * 150L
                repeatCount = ObjectAnimator.INFINITE
                repeatMode = ObjectAnimator.REVERSE
                start()
            }
        }
    }

    private fun stopTypingDotsAnimation() {
        typingDotAnimators.forEach { it.cancel() }
        typingDotAnimators = emptyList()
    }

    // ════════════════════════════════════════════════════════════════════════
    // Navigation
    // ════════════════════════════════════════════════════════════════════════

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
