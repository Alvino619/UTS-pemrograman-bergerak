package com.smartai.assistant.data.repository;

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
 *    ↕ observe/collect
 * ViewModel
 *    ↕ call
 * ChatRepository          ← layer ini
 *    ↕ SQL via DAO
 * ChatDao → AppDatabase (Room / SQLite)
 * ```
 *
 * ## Penggunaan di ViewModel
 * ```kotlin
 * class ChatViewModel(private val repo: ChatRepository) : ViewModel() {
 *
 *    val messages = repo.getAllMessages()
 *        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
 *
 *    fun send(text: String, sessionId: String) {
 *        viewModelScope.launch {
 *            repo.saveMessage(text, isUser = true, sessionId = sessionId)
 *        }
 *    }
 * }
 * ```
 *
 * @param chatDao DAO yang diinjeksikan untuk akses database lokal.
 *  Di-supply dari [com.smartai.assistant.di.AppContainer].
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u000e\u0010\u0005\u001a\u00020\u0006H\u0086@\u00a2\u0006\u0002\u0010\u0007J\u0012\u0010\b\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000b0\n0\tJ\u001c\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000b0\n2\u0006\u0010\r\u001a\u00020\u000eH\u0086@\u00a2\u0006\u0002\u0010\u000fJ\u001a\u0010\u0010\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000b0\n0\t2\u0006\u0010\r\u001a\u00020\u000eJ&\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u000e2\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\r\u001a\u00020\u000eH\u0086@\u00a2\u0006\u0002\u0010\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0017"}, d2 = {"Lcom/smartai/assistant/data/repository/ChatRepository;", "", "chatDao", "Lcom/smartai/assistant/data/local/dao/ChatDao;", "(Lcom/smartai/assistant/data/local/dao/ChatDao;)V", "clearHistory", "", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllMessages", "Lkotlinx/coroutines/flow/Flow;", "", "Lcom/smartai/assistant/data/local/entity/ChatEntity;", "getSessionMessages", "sessionId", "", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "observeSessionMessages", "saveMessage", "", "message", "isUser", "", "(Ljava/lang/String;ZLjava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public final class ChatRepository {
    @org.jetbrains.annotations.NotNull()
    private final com.smartai.assistant.data.local.dao.ChatDao chatDao = null;
    
    public ChatRepository(@org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.local.dao.ChatDao chatDao) {
        super();
    }
    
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
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object saveMessage(@org.jetbrains.annotations.NotNull()
    java.lang.String message, boolean isUser, @org.jetbrains.annotations.NotNull()
    java.lang.String sessionId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Long> $completion) {
        return null;
    }
    
    /**
     * Mengambil seluruh riwayat pesan dari semua sesi sebagai reaktif [Flow].
     *
     * Room secara otomatis memancarkan daftar terbaru setiap kali ada
     * INSERT atau DELETE — UI tidak perlu polling secara manual.
     *
     * Cocok digunakan di HistoryActivity:
     * ```kotlin
     * repo.getAllMessages().collectLatest { messages ->
     *    adapter.submitList(messages)
     * }
     * ```
     *
     * @return [Flow]<[List]<[ChatEntity]>> terurut dari terbaru ke terlama.
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> getAllMessages() {
        return null;
    }
    
    /**
     * Mengambil semua pesan yang termasuk dalam satu sesi percakapan.
     *
     * Digunakan saat user membuka detail riwayat sesi tertentu dari HistoryActivity.
     * Pesan diurutkan kronologis (terlama ke terbaru) oleh DAO.
     *
     * @param sessionId ID sesi yang riwayat pesannya ingin diambil.
     * @return [List]<[ChatEntity]> milik sesi tersebut; kosong jika sesi tidak ada.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getSessionMessages(@org.jetbrains.annotations.NotNull()
    java.lang.String sessionId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> $completion) {
        return null;
    }
    
    /**
     * Mengamati pesan dalam satu sesi percakapan secara **reaktif**.
     *
     * Mengembalikan [Flow] yang memancarkan list terbaru setiap kali ada pesan
     * baru disisipkan ke sesi ini. Digunakan oleh [ChatViewModel] untuk
     * memperbarui UI secara otomatis tanpa polling manual:
     *
     * ```kotlin
     * repository.observeSessionMessages(sessionId)
     *    .catch { / * handle error * / }
     *    .collect { entities -> _messages.value = entities.map { it.toMessage() } }
     * ```
     *
     * @param sessionId ID sesi percakapan aktif yang pesannya ingin diamati.
     * @return [Flow]<[List]<[ChatEntity]>> terurut kronologis (terlama ke terbaru).
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.smartai.assistant.data.local.entity.ChatEntity>> observeSessionMessages(@org.jetbrains.annotations.NotNull()
    java.lang.String sessionId) {
        return null;
    }
    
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
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object clearHistory(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
}