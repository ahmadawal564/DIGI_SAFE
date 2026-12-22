package com.ahmadawalludin.digisafe.data.remote

import kotlinx.coroutines.CancellationException
import retrofit2.Response

/**
 * Menjalankan satu panggilan Retrofit dan mengubah semua kemungkinan hasilnya
 * (sukses, kode HTTP gagal, jaringan mati, JSON rusak) menjadi [ApiResult].
 * Tidak pernah melempar kesalahan jaringan ke pemanggil.
 */
suspend fun <T> safeApiCall(block: suspend () -> Response<ApiEnvelope<T>>): ApiResult<T> =
    try {
        val response = block()
        ApiResponseMapper.fromHttp(
            code = response.code(),
            body = response.body(),
            errorText = if (response.isSuccessful) null else response.errorBody()?.string()
        )
    } catch (e: CancellationException) {
        throw e // pembatalan coroutine (mis. layar ditutup) bukan kesalahan jaringan
    } catch (e: Exception) {
        ApiResult.Failure(ApiResponseMapper.fromThrowable(e))
    }
