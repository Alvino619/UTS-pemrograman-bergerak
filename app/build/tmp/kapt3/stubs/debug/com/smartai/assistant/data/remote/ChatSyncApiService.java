package com.smartai.assistant.data.remote;

/**
 * Endpoint REST untuk mengunggah riwayat chat ke server.
 *
 * Dipakai [com.smartai.assistant.service.ChatSyncService] lewat
 * [com.smartai.assistant.data.repository.ChatRepository.syncPendingMessages].
 *
 * Base URL-nya sama dengan [ItemApiService] — JSONPlaceholder sebagai server dummy
 * (lihat [RetrofitInstance]). Endpoint `/posts` menerima JSON apa pun dan membalas
 * dengan `id`, jadi alur unggah bisa didemokan end-to-end tanpa backend asli.
 * Saat backend SmartAI tersedia, cukup ubah path di anotasi [POST] dan [RetrofitInstance.BASE_URL].
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\bf\u0018\u00002\u00020\u0001J\u001e\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\b\b\u0001\u0010\u0005\u001a\u00020\u0006H\u00a7@\u00a2\u0006\u0002\u0010\u0007\u00a8\u0006\b"}, d2 = {"Lcom/smartai/assistant/data/remote/ChatSyncApiService;", "", "syncChat", "Lretrofit2/Response;", "Lcom/smartai/assistant/data/remote/model/ChatSyncResponse;", "chat", "Lcom/smartai/assistant/data/remote/model/ChatSyncRequest;", "(Lcom/smartai/assistant/data/remote/model/ChatSyncRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public abstract interface ChatSyncApiService {
    
    /**
     * Mengunggah satu pesan riwayat chat.
     *
     * @param chat Body JSON pesan yang akan disimpan server.
     * @return [Response] berisi [ChatSyncResponse]; `isSuccessful == false` berarti
     *  pesan **belum** boleh ditandai tersinkron.
     */
    @retrofit2.http.POST(value = "posts")
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object syncChat(@retrofit2.http.Body()
    @org.jetbrains.annotations.NotNull()
    com.smartai.assistant.data.remote.model.ChatSyncRequest chat, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.smartai.assistant.data.remote.model.ChatSyncResponse>> $completion);
}