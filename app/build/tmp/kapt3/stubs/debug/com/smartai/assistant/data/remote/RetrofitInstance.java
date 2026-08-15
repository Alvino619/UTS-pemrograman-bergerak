package com.smartai.assistant.data.remote;

/**
 * Singleton Retrofit untuk [ItemApiService] dan [ChatSyncApiService].
 *
 * Base URL memakai JSONPlaceholder sebagai endpoint dummy — ganti [BASE_URL]
 * dengan API asli saat backend sudah tersedia; bentuk [ItemApiService] tidak
 * perlu berubah selama skema responsnya sama.
 *
 * `by lazy` -> OkHttpClient & Retrofit hanya dibangun sekali, saat [api] atau
 * [chatSyncApi] pertama kali diakses (dipanggil dari [com.smartai.assistant.di.AppContainer]).
 * Kedua service berbagi satu instance Retrofit & OkHttp (connection pool ikut dipakai bersama).
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T\u00a2\u0006\u0002\n\u0000R\u001b\u0010\u0007\u001a\u00020\b8FX\u0086\u0084\u0002\u00a2\u0006\f\n\u0004\b\u000b\u0010\f\u001a\u0004\b\t\u0010\nR\u001b\u0010\r\u001a\u00020\u000e8FX\u0086\u0084\u0002\u00a2\u0006\f\n\u0004\b\u0011\u0010\f\u001a\u0004\b\u000f\u0010\u0010R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001b\u0010\u0016\u001a\u00020\u00178BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\u001a\u0010\f\u001a\u0004\b\u0018\u0010\u0019\u00a8\u0006\u001b"}, d2 = {"Lcom/smartai/assistant/data/remote/RetrofitInstance;", "", "()V", "BASE_URL", "", "TIMEOUT_SECONDS", "", "api", "Lcom/smartai/assistant/data/remote/ItemApiService;", "getApi", "()Lcom/smartai/assistant/data/remote/ItemApiService;", "api$delegate", "Lkotlin/Lazy;", "chatSyncApi", "Lcom/smartai/assistant/data/remote/ChatSyncApiService;", "getChatSyncApi", "()Lcom/smartai/assistant/data/remote/ChatSyncApiService;", "chatSyncApi$delegate", "loggingInterceptor", "Lokhttp3/logging/HttpLoggingInterceptor;", "okHttpClient", "Lokhttp3/OkHttpClient;", "retrofit", "Lretrofit2/Retrofit;", "getRetrofit", "()Lretrofit2/Retrofit;", "retrofit$delegate", "app_debug"})
public final class RetrofitInstance {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String BASE_URL = "https://jsonplaceholder.typicode.com/";
    private static final long TIMEOUT_SECONDS = 15L;
    @org.jetbrains.annotations.NotNull()
    private static final okhttp3.logging.HttpLoggingInterceptor loggingInterceptor = null;
    @org.jetbrains.annotations.NotNull()
    private static final okhttp3.OkHttpClient okHttpClient = null;
    @org.jetbrains.annotations.NotNull()
    private static final kotlin.Lazy retrofit$delegate = null;
    
    /**
     * CRUD item (materi Retrofit) — dipakai [com.smartai.assistant.ui.demo.ListActivity].
     */
    @org.jetbrains.annotations.NotNull()
    private static final kotlin.Lazy api$delegate = null;
    
    /**
     * Unggah riwayat chat — dipakai [com.smartai.assistant.service.ChatSyncService].
     */
    @org.jetbrains.annotations.NotNull()
    private static final kotlin.Lazy chatSyncApi$delegate = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.smartai.assistant.data.remote.RetrofitInstance INSTANCE = null;
    
    private RetrofitInstance() {
        super();
    }
    
    private final retrofit2.Retrofit getRetrofit() {
        return null;
    }
    
    /**
     * CRUD item (materi Retrofit) — dipakai [com.smartai.assistant.ui.demo.ListActivity].
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.data.remote.ItemApiService getApi() {
        return null;
    }
    
    /**
     * Unggah riwayat chat — dipakai [com.smartai.assistant.service.ChatSyncService].
     */
    @org.jetbrains.annotations.NotNull()
    public final com.smartai.assistant.data.remote.ChatSyncApiService getChatSyncApi() {
        return null;
    }
}