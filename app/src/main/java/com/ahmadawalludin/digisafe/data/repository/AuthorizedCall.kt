package com.ahmadawalludin.digisafe.data.repository

import com.ahmadawalludin.digisafe.data.remote.ApiEnvelope
import com.ahmadawalludin.digisafe.data.remote.ApiError
import com.ahmadawalludin.digisafe.data.remote.ApiResult
import com.ahmadawalludin.digisafe.data.remote.TokenStore
import com.ahmadawalludin.digisafe.data.remote.safeApiCall
import retrofit2.Response

/**
 * Menjalankan panggilan yang butuh token: mengambil token dari DataStore, memanggil server,
 * dan jika server menjawab 401 (token salah/kedaluwarsa) token lokal dihapus.
 * Tanpa token, permintaan TIDAK dikirim (hasilnya [ApiError.NotLoggedIn]).
 */
internal suspend fun <T> TokenStore.authorized(
    call: suspend (bearer: String) -> Response<ApiEnvelope<T>>
): ApiResult<T> {
    val token = token() ?: return ApiResult.Failure(ApiError.NotLoggedIn)
    val result = safeApiCall { call("Bearer $token") }
    if (result.errorOrNull()?.isUnauthorized == true) {
        clear()
    }
    return result
}
