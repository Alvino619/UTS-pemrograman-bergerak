package com.smartai.assistant.data.remote

import com.smartai.assistant.data.remote.model.ChatSyncRequest
import com.smartai.assistant.data.remote.model.ChatSyncResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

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
interface ChatSyncApiService {

    /**
     * Mengunggah satu pesan riwayat chat.
     *
     * @param chat Body JSON pesan yang akan disimpan server.
     * @return [Response] berisi [ChatSyncResponse]; `isSuccessful == false` berarti
     *   pesan **belum** boleh ditandai tersinkron.
     */
    @POST("posts")
    suspend fun syncChat(@Body chat: ChatSyncRequest): Response<ChatSyncResponse>
}
