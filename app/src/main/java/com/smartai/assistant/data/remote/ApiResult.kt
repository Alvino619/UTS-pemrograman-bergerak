package com.smartai.assistant.data.remote

/**
 * Wrapper hasil panggilan REST API, supaya ViewModel/UI cukup menangani
 * Success/Error tanpa perlu tahu detail [retrofit2.HttpException] atau
 * [java.io.IOException] yang dilempar Retrofit/OkHttp.
 */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}

/** Transformasi data di dalam [ApiResult.Success]; [ApiResult.Error] diteruskan apa adanya. */
inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(data))
    is ApiResult.Error -> this
}
