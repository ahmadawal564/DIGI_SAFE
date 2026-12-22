package com.ahmadawalludin.digisafe.data.remote

import com.google.gson.Gson
import com.google.gson.JsonParseException
import java.io.IOException
import java.io.InterruptedIOException
import java.net.SocketTimeoutException

/** Jenis kegagalan saat memanggil API. Tidak pernah berisi kata sandi atau token. */
sealed interface ApiError {

    /** Belum ada token tersimpan, jadi permintaan tidak dikirim. */
    data object NotLoggedIn : ApiError

    /** Tidak ada koneksi / server tidak terjangkau (XAMPP mati, alamat salah, tidak ada internet). */
    data object NoConnection : ApiError

    /** Server terlalu lama menjawab. */
    data object Timeout : ApiError

    /** Server menjawab dengan kode HTTP gagal (4xx / 5xx). */
    data class Server(
        val httpCode: Int,
        /** Pesan dari server (bisa kosong, mis. jika yang menjawab halaman error Apache). */
        val serverMessage: String,
        /** Pesan per kolom, mis. {"email": "Email sudah terdaftar"}. */
        val fieldErrors: Map<String, String>
    ) : ApiError

    /** Server menjawab, tetapi isinya bukan JSON DIGI SAFE yang dikenal. */
    data object Malformed : ApiError

    data class Unknown(val detail: String) : ApiError

    val isUnauthorized: Boolean get() = this is Server && httpCode == 401
    val isConflict: Boolean get() = this is Server && httpCode == 409
    val isValidation: Boolean get() = this is Server && (httpCode == 400 || httpCode == 422)

    /** Kalimat siap tampil untuk pengguna (bahasa Indonesia). */
    fun userMessage(): String = when (this) {
        NotLoggedIn -> "Silakan masuk terlebih dahulu."
        NoConnection -> "Tidak dapat terhubung ke server. Pastikan XAMPP (Apache dan MySQL) menyala dan alamat server benar."
        Timeout -> "Server terlalu lama menjawab. Coba lagi."
        Malformed -> "Jawaban server tidak dapat dibaca. Pastikan alamat server benar."
        is Unknown -> "Terjadi kesalahan yang tidak dikenal."
        is Server -> when {
            serverMessage.isNotBlank() -> serverMessage
            httpCode == 404 -> "Alamat API tidak ditemukan (404). Periksa BASE_URL dan folder server."
            httpCode == 401 -> "Sesi berakhir, silakan masuk lagi."
            httpCode == 429 -> "Terlalu banyak percobaan. Coba lagi nanti."
            httpCode >= 500 -> "Terjadi kesalahan pada server."
            else -> "Permintaan ditolak server (kode $httpCode)."
        }
    }
}

/** Hasil pemanggilan API: berhasil membawa data, atau gagal membawa [ApiError]. */
sealed interface ApiResult<out T> {

    data class Success<T>(val data: T) : ApiResult<T>

    data class Failure(val error: ApiError) : ApiResult<Nothing>

    fun getOrNull(): T? = (this as? Success<T>)?.data

    fun errorOrNull(): ApiError? = (this as? Failure)?.error

    fun <R> map(transform: (T) -> R): ApiResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Failure -> this
    }
}

/**
 * Mengubah jawaban HTTP atau kesalahan jaringan menjadi [ApiResult].
 * Kotlin murni (tanpa Android/Retrofit) agar bisa diuji unit.
 */
object ApiResponseMapper {

    private val gson = Gson()

    /**
     * @param code kode HTTP
     * @param body isi JSON yang sudah di-parse (hanya ada jika kode 2xx)
     * @param errorText isi mentah jawaban gagal (kode 4xx/5xx), boleh null
     */
    fun <T> fromHttp(code: Int, body: ApiEnvelope<T>?, errorText: String?): ApiResult<T> {
        if (code in 200..299) {
            val data = body?.data
            return when {
                body == null || data == null -> ApiResult.Failure(ApiError.Malformed)
                !body.success -> ApiResult.Failure(ApiError.Server(code, body.message, body.errors.orEmpty()))
                else -> ApiResult.Success(data)
            }
        }
        return ApiResult.Failure(parseServerError(code, errorText))
    }

    private fun parseServerError(code: Int, errorText: String?): ApiError.Server {
        val envelope = try {
            if (errorText.isNullOrBlank()) null else gson.fromJson(errorText, ErrorBody::class.java)
        } catch (e: JsonParseException) {
            null // mis. halaman HTML error dari Apache
        }
        return ApiError.Server(code, envelope?.message.orEmpty(), envelope?.errors.orEmpty())
    }

    fun fromThrowable(t: Throwable): ApiError = when (t) {
        is SocketTimeoutException, is InterruptedIOException -> ApiError.Timeout
        is IOException -> ApiError.NoConnection
        is JsonParseException -> ApiError.Malformed
        else -> ApiError.Unknown(t.javaClass.simpleName)
    }

    private class ErrorBody(
        val message: String? = null,
        val errors: Map<String, String>? = null
    )
}
