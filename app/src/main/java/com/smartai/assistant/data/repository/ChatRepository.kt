package com.smartai.assistant.data.repository

import android.content.Context
import com.smartai.assistant.data.local.dao.ChatDao
import com.smartai.assistant.data.local.entity.ChatEntity
import com.smartai.assistant.data.remote.AiApiService
import com.smartai.assistant.data.remote.AiService
import com.smartai.assistant.data.remote.ApiResult
import com.smartai.assistant.data.remote.ChatSyncApiService
import com.smartai.assistant.data.remote.model.ChatSyncRequest
import com.smartai.assistant.utils.NetworkUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.IOException

/**
 * Repository sebagai **single source of truth** untuk data percakapan.
 *
 * Mengabstraksi detail implementasi penyimpanan (Room, Retrofit, cache) dari
 * layer ViewModel dan UseCase. ViewModel tidak perlu tahu apakah data berasal
 * dari database lokal atau jaringan — semua dikelola di sini.
 *
 * ## Arsitektur
 * ```
 * UI (Activity/Fragment)
 *     ↕ observe/collect
 * ViewModel
 *     ↕ call
 * ChatRepository          ← layer ini
 *     ↕ SQL via DAO
 * ChatDao → AppDatabase (Room / SQLite)
 * ```
 *
 * ## Penggunaan di ViewModel
 * ```kotlin
 * class ChatViewModel(private val repo: ChatRepository) : ViewModel() {
 *
 *     val messages = repo.getAllMessages()
 *         .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
 *
 *     fun send(text: String, sessionId: String) {
 *         viewModelScope.launch {
 *             repo.saveMessage(text, isUser = true, sessionId = sessionId)
 *         }
 *     }
 * }
 * ```
 *
 * @param chatDao DAO yang diinjeksikan untuk akses database lokal.
 *   Di-supply dari [com.smartai.assistant.di.AppContainer].
 * @param appContext **Application context** (bukan Activity) untuk pengecekan koneksi
 *   lewat [NetworkUtils]. Repository hidup selama proses aplikasi, jadi menyimpan
 *   Activity context di sini akan menyebabkan memory leak.
 * @param aiService Mesin jawaban AI. Saat ini dipakai sebagai isi jalur online
 *   selama [AiApiService] belum punya endpoint — lihat [requestAiResponse].
 * @param chatSyncApi Endpoint unggah riwayat chat, dipakai [syncPendingMessages].
 */
class ChatRepository(
    private val chatDao: ChatDao,
    private val appContext: Context,
    private val aiService: AiService,
    private val chatSyncApi: ChatSyncApiService
) {

    companion object {
        /**
         * Pesan yang dikembalikan saat request dibatalkan karena tidak ada internet.
         *
         * Kalimatnya sengaja menjelaskan jalan keluarnya: mesin rule-based
         * ([AiService]) tetap bisa menjawab pertanyaan dasar tanpa jaringan.
         */
        const val MESSAGE_NO_CONNECTION =
            "Tidak ada koneksi internet. SmartAI tetap bisa menjawab pertanyaan dasar secara offline."
    }

    // ══════════════════════════════════════════════════════════════════════
    // Network gate + remote operations
    // ══════════════════════════════════════════════════════════════════════

    /** Status koneksi saat ini — dipakai [com.smartai.assistant.ui.chat.ChatViewModel] untuk banner offline. */
    fun isOnline(): Boolean = NetworkUtils.isNetworkAvailable(appContext)

    /** Jenis koneksi saat ini: "WiFi", "Seluler", atau "Tidak Ada Koneksi". */
    fun getConnectionType(): String = NetworkUtils.getConnectionType(appContext)

    /**
     * Meminta respons AI lewat jalur **online**, dengan pengecekan koneksi sebagai gerbang.
     *
     * ## Alur
     * ```
     * requestAiResponse(prompt)
     *   ├─ NetworkUtils.isNetworkAvailable() == false
     *   │     └─> ApiResult.Error(MESSAGE_NO_CONNECTION)   ← request TIDAK pernah dikirim
     *   └─ true
     *         └─> panggil API seperti biasa ─> ApiResult.Success(jawaban)
     * ```
     *
     * Mengecek koneksi lebih dulu menghindari perjalanan sia-sia ke stack jaringan:
     * tanpa gerbang ini, Retrofit tetap membuka socket, menunggu timeout, lalu melempar
     * [java.io.IOException] — beberapa detik terbuang untuk kegagalan yang sudah pasti.
     *
     * **Catatan implementasi:** [AiApiService] masih berupa stub tanpa endpoint, jadi
     * jalur online saat ini diisi [AiService] (rule-based) dan dibungkus sebagai
     * [ApiResult.Success]. Saat endpoint sudah ada, cukup ganti isi blok `try` dengan:
     * ```kotlin
     * val response = aiApiService.chat(ChatRequest(prompt))
     * if (response.isSuccessful && response.body() != null) {
     *     ApiResult.Success(response.body()!!.content)
     * } else {
     *     ApiResult.Error("Server error ${response.code()}")
     * }
     * ```
     * Gerbang koneksi di atasnya tidak perlu diubah.
     *
     * @param prompt Teks pertanyaan pengguna.
     * @return [ApiResult.Success] berisi jawaban AI, atau [ApiResult.Error] berisi
     *   [MESSAGE_NO_CONNECTION] bila perangkat sedang offline.
     */
    suspend fun requestAiResponse(prompt: String): ApiResult<String> {
        // ── GERBANG KONEKSI — dijalankan SEBELUM menyentuh Retrofit ──────────
        if (!NetworkUtils.isNetworkAvailable(appContext, tag = "ChatRepository")) {
            Timber.w("Request AI dibatalkan — perangkat offline (%s)", getConnectionType())
            return ApiResult.Error(MESSAGE_NO_CONNECTION)
        }

        // ── Ada koneksi → lanjutkan proses seperti biasa ─────────────────────
        return withContext(Dispatchers.IO) {
            try {
                // TODO(AiApiService): ganti dengan panggilan Retrofit saat endpoint tersedia.
                val answer = aiService.getResponse(prompt)
                ApiResult.Success(answer)
            } catch (e: Exception) {
                // Koneksi bisa putus di tengah jalan — hasil isNetworkAvailable() hanyalah
                // snapshot, jadi error handling tetap wajib ada.
                Timber.e(e, "Request AI gagal meski koneksi terdeteksi tersedia")
                ApiResult.Error(e.message ?: "Gagal menghubungi layanan AI.")
            }
        }
    }

    /**
     * Mengunggah seluruh pesan yang belum tersinkron ke server, satu per satu.
     *
     * Dipanggil [com.smartai.assistant.service.ChatSyncService] dari
     * `Dispatchers.IO`. Logika sinkronisasi sengaja ditaruh di sini, bukan di dalam
     * Service: Service mengurus siklus hidup Android (foreground, notifikasi, broadcast),
     * repository mengurus data — sehingga fungsi ini bisa dipakai ulang (mis. dari
     * WorkManager) dan diuji tanpa Android framework.
     *
     * Alur per pesan: POST ke server → **baru** ditandai `is_synced = 1`. Pesan yang
     * gagal dibiarkan apa adanya supaya ikut lagi pada percobaan berikutnya (at-least-once).
     *
     * @param onProgress Dipanggil setiap satu pesan selesai diproses:
     *   `(nomorPesan, totalPesan)` — dipakai Service untuk memperbarui teks notifikasi.
     * @return [ApiResult.Success] berisi jumlah pesan yang berhasil diunggah (`0` bila
     *   memang tidak ada yang perlu dikirim), atau [ApiResult.Error] bila perangkat
     *   offline / seluruh percobaan gagal.
     */
    suspend fun syncPendingMessages(
        onProgress: (current: Int, total: Int) -> Unit = { _, _ -> }
    ): ApiResult<Int> = withContext(Dispatchers.IO) {
        // Gerbang koneksi yang sama seperti requestAiResponse — jangan buang waktu
        // membuka socket kalau sudah pasti gagal.
        if (!NetworkUtils.isNetworkAvailable(appContext, tag = "ChatSync")) {
            return@withContext ApiResult.Error(MESSAGE_NO_CONNECTION)
        }

        val pending = chatDao.getUnsyncedChats()
        if (pending.isEmpty()) {
            Timber.d("Tidak ada pesan yang perlu disinkronkan")
            return@withContext ApiResult.Success(0)
        }

        Timber.d("Mulai sinkronisasi %d pesan…", pending.size)
        val syncedIds = mutableListOf<Long>()

        pending.forEachIndexed { index, chat ->
            try {
                val response = chatSyncApi.syncChat(
                    ChatSyncRequest(
                        sessionId = chat.sessionId,
                        message   = chat.message,
                        isUser    = chat.isUser,
                        timestamp = chat.timestamp
                    )
                )
                if (response.isSuccessful) {
                    syncedIds += chat.id
                } else {
                    Timber.w("Pesan id=%d ditolak server (HTTP %d)", chat.id, response.code())
                }
            } catch (e: IOException) {
                // Koneksi putus di tengah jalan — hentikan lebih awal, sisa pesan
                // tetap `is_synced = 0` dan akan dicoba lagi nanti.
                Timber.e(e, "Koneksi terputus saat menyinkronkan pesan id=%d", chat.id)
                return@forEachIndexed
            } catch (e: Exception) {
                Timber.e(e, "Gagal menyinkronkan pesan id=%d", chat.id)
            } finally {
                onProgress(index + 1, pending.size)
            }
        }

        // Tandai tersinkron HANYA untuk pesan yang benar-benar diterima server.
        if (syncedIds.isNotEmpty()) chatDao.markAsSynced(syncedIds)

        Timber.d("Sinkronisasi selesai — %d dari %d pesan terkirim", syncedIds.size, pending.size)

        if (syncedIds.isEmpty()) {
            ApiResult.Error("Sinkronisasi gagal — tidak ada pesan yang berhasil dikirim.")
        } else {
            ApiResult.Success(syncedIds.size)
        }
    }

    /**
     * Jawaban **offline** dari mesin rule-based — dipakai sebagai fallback ketika
     * [requestAiResponse] mengembalikan [ApiResult.Error].
     *
     * @param prompt Teks pertanyaan pengguna.
     * @return jawaban dasar yang tidak memerlukan jaringan sama sekali.
     */
    suspend fun getOfflineResponse(prompt: String): String = aiService.getResponse(prompt)

    // ══════════════════════════════════════════════════════════════════════
    // Write operations
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Menyimpan satu pesan baru ke database lokal.
     *
     * Membungkus pembuatan [ChatEntity] agar ViewModel tidak perlu tahu
     * detail struktur entitas — ViewModel cukup memberikan data primitif.
     *
     * Fungsi `suspend` → harus dipanggil dari dalam coroutine scope
     * (misalnya `viewModelScope.launch { ... }`).
     *
     * @param message Teks isi pesan yang akan disimpan. Tidak boleh kosong.
     * @param isUser `true` jika pesan dari pengguna; `false` jika dari AI.
     * @param sessionId ID sesi percakapan tempat pesan ini dikirimkan.
     * @return Row ID dari pesan yang berhasil disimpan ke SQLite.
     */
    suspend fun saveMessage(
        message:   String,
        isUser:    Boolean,
        sessionId: String
    ): Long {
        val entity = ChatEntity(
            message   = message,
            isUser    = isUser,
            sessionId = sessionId,
            timestamp = System.currentTimeMillis()
        )
        return chatDao.insertChat(entity)
    }

    // ══════════════════════════════════════════════════════════════════════
    // Read operations
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Mengambil seluruh riwayat pesan dari semua sesi sebagai reaktif [Flow].
     *
     * Room secara otomatis memancarkan daftar terbaru setiap kali ada
     * INSERT atau DELETE — UI tidak perlu polling secara manual.
     *
     * Cocok digunakan di HistoryActivity:
     * ```kotlin
     * repo.getAllMessages().collectLatest { messages ->
     *     adapter.submitList(messages)
     * }
     * ```
     *
     * @return [Flow]<[List]<[ChatEntity]>> terurut dari terbaru ke terlama.
     */
    fun getAllMessages(): Flow<List<ChatEntity>> = chatDao.getAllChats()

    /**
     * Mengambil semua pesan yang termasuk dalam satu sesi percakapan.
     *
     * Digunakan saat user membuka detail riwayat sesi tertentu dari HistoryActivity.
     * Pesan diurutkan kronologis (terlama ke terbaru) oleh DAO.
     *
     * @param sessionId ID sesi yang riwayat pesannya ingin diambil.
     * @return [List]<[ChatEntity]> milik sesi tersebut; kosong jika sesi tidak ada.
     */
    suspend fun getSessionMessages(sessionId: String): List<ChatEntity> =
        chatDao.getBySession(sessionId)

    /**
     * Mengamati pesan dalam satu sesi percakapan secara **reaktif**.
     *
     * Mengembalikan [Flow] yang memancarkan list terbaru setiap kali ada pesan
     * baru disisipkan ke sesi ini. Digunakan oleh [ChatViewModel] untuk
     * memperbarui UI secara otomatis tanpa polling manual:
     *
     * ```kotlin
     * repository.observeSessionMessages(sessionId)
     *     .catch { /* handle error */ }
     *     .collect { entities -> _messages.value = entities.map { it.toMessage() } }
     * ```
     *
     * @param sessionId ID sesi percakapan aktif yang pesannya ingin diamati.
     * @return [Flow]<[List]<[ChatEntity]>> terurut kronologis (terlama ke terbaru).
     */
    fun observeSessionMessages(sessionId: String): Flow<List<ChatEntity>> =
        chatDao.observeBySession(sessionId)

    // ══════════════════════════════════════════════════════════════════════
    // Delete operations
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Menghapus seluruh riwayat percakapan secara permanen dari database lokal.
     *
     * Dipanggil dari HistoryViewModel ketika user mengonfirmasi dialog
     * "Hapus Semua" di HistoryActivity. Flow [getAllMessages] akan otomatis
     * memancarkan list kosong setelah operasi ini selesai.
     *
     * **Peringatan:** Operasi ini tidak dapat dibatalkan (tidak ada soft-delete
     * atau recycle bin). Tampilkan konfirmasi kepada user sebelum memanggil ini.
     */
    suspend fun clearHistory() = chatDao.deleteAll()
}
