package com.smartai.assistant.data.repository

import com.smartai.assistant.data.remote.ApiResult
import com.smartai.assistant.data.remote.ItemApiService
import com.smartai.assistant.data.remote.map
import com.smartai.assistant.data.remote.model.ItemRequest
import com.smartai.assistant.data.remote.model.ItemResponse
import com.smartai.assistant.ui.demo.DemoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Repository CRUD ke REST API (Retrofit) — pelengkap/pengganti [ItemRepository] (SQLite lokal)
 * untuk data [DemoItem].
 *
 * Setiap fungsi membungkus panggilan [ItemApiService] lewat [safeApiCall], yang menangani
 * response gagal ([Response.isSuccessful] == false) maupun exception jaringan
 * ([IOException] = tidak ada koneksi, [HttpException] = error HTTP lain) dan
 * mengonversinya menjadi [ApiResult] — caller (ViewModel) tidak perlu try-catch sendiri.
 *
 * @param apiService Di-supply dari [com.smartai.assistant.di.AppContainer]
 *   (default [com.smartai.assistant.data.remote.RetrofitInstance.api]).
 */
class ItemRemoteRepository(private val apiService: ItemApiService) {

    suspend fun getItems(): ApiResult<List<DemoItem>> =
        safeApiCall { apiService.getItems() }.map { list -> list.map { it.toDemoItem() } }

    suspend fun getItemById(id: Int): ApiResult<DemoItem> =
        safeApiCall { apiService.getItemById(id) }.map { it.toDemoItem() }

    suspend fun createItem(item: DemoItem): ApiResult<DemoItem> =
        safeApiCall { apiService.createItem(item.toItemRequest()) }.map { it.toDemoItem() }

    suspend fun updateItem(id: Int, item: DemoItem): ApiResult<DemoItem> =
        safeApiCall { apiService.updateItem(id, item.toItemRequest()) }.map { it.toDemoItem() }

    suspend fun deleteItem(id: Int): ApiResult<Unit> =
        safeApiCall { apiService.deleteItem(id) }

    /**
     * Menjalankan [block] di `Dispatchers.IO` dan menangkap tiga sumber kegagalan:
     * response HTTP gagal, tidak ada koneksi ([IOException]), atau error HTTP lain
     * ([HttpException]) — semuanya diubah menjadi [ApiResult.Error] yang aman
     * ditampilkan ke user, tidak pernah menyebabkan crash.
     */
    private suspend fun <T> safeApiCall(block: suspend () -> Response<T>): ApiResult<T> =
        withContext(Dispatchers.IO) {
            try {
                val response = block()
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error("Server error ${response.code()}: ${response.message()}")
                }
            } catch (e: IOException) {
                ApiResult.Error("Tidak ada koneksi internet. Periksa jaringan Anda.")
            } catch (e: HttpException) {
                ApiResult.Error("Gagal terhubung ke server (${e.code()}).")
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Terjadi kesalahan tak terduga.")
            }
        }

    // ── Mapping domain <-> DTO ────────────────────────────────────────────
    // JSONPlaceholder tidak punya kolom tanggal, jadi item dari server diberi placeholder "-".

    private fun ItemResponse.toDemoItem() = DemoItem(
        id        = id.toLong(),
        nama      = nama,
        deskripsi = deskripsi,
        tanggal   = "-"
    )

    private fun DemoItem.toItemRequest() = ItemRequest(nama = nama, deskripsi = deskripsi)
}
