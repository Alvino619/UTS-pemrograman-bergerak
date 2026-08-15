package com.smartai.assistant.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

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
object RetrofitInstance {

    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"
    private const val TIMEOUT_SECONDS = 15L

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        // BODY: cetak header + isi request/response ke Logcat.
        // Hanya untuk debug — jangan pakai level BODY di build release
        // (bisa membocorkan data sensitif ke log perangkat).
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /** CRUD item (materi Retrofit) — dipakai [com.smartai.assistant.ui.demo.ListActivity]. */
    val api: ItemApiService by lazy { retrofit.create(ItemApiService::class.java) }

    /** Unggah riwayat chat — dipakai [com.smartai.assistant.service.ChatSyncService]. */
    val chatSyncApi: ChatSyncApiService by lazy { retrofit.create(ChatSyncApiService::class.java) }
}
