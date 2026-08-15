package com.smartai.assistant.data.remote

import com.smartai.assistant.data.remote.model.ItemRequest
import com.smartai.assistant.data.remote.model.ItemResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Endpoint REST API CRUD untuk item (materi Retrofit).
 *
 * Base URL dummy: JSONPlaceholder (lihat [RetrofitInstance]) — endpoint
 * `/posts` dipakai sebagai contoh, karena project ini belum punya backend
 * asli. GET pada JSONPlaceholder mengembalikan data statis; POST/PUT/DELETE
 * selalu membalas sukses tapi tidak benar-benar menyimpan perubahan di
 * server — cukup untuk mendemokan pemanggilan Retrofit end-to-end.
 */
interface ItemApiService {

    @GET("posts")
    suspend fun getItems(): Response<List<ItemResponse>>

    @GET("posts/{id}")
    suspend fun getItemById(@Path("id") id: Int): Response<ItemResponse>

    @POST("posts")
    suspend fun createItem(@Body item: ItemRequest): Response<ItemResponse>

    @PUT("posts/{id}")
    suspend fun updateItem(@Path("id") id: Int, @Body item: ItemRequest): Response<ItemResponse>

    @DELETE("posts/{id}")
    suspend fun deleteItem(@Path("id") id: Int): Response<Unit>
}
