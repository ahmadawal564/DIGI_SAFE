package com.ahmadawalludin.digisafe.data.auth

import com.ahmadawalludin.digisafe.data.remote.ApiError

/** Kolom formulir yang bisa diberi pesan kesalahan dari server. */
enum class AuthField { NAME, EMAIL, PASSWORD }

/**
 * Pesan siap tampil untuk layar Masuk / Daftar.
 * @param message kalimat umum (dipakai untuk Snackbar atau bila tidak ada kolom yang cocok)
 * @param fieldMessages pesan yang ditempel pada kolom tertentu
 * @param retryAfterSeconds waktu tunggu dari server (hanya untuk HTTP 429)
 */
data class AuthFeedback(
    val message: String,
    val fieldMessages: Map<AuthField, String> = emptyMap(),
    val retryAfterSeconds: Int? = null
)

/**
 * Mengubah [ApiError] dari server menjadi pesan untuk pengguna.
 * Kotlin murni (tanpa Android) agar bisa diuji unit memakai JSON asli server.
 * Tidak pernah memuat kata sandi atau token.
 */
object AuthFormMapper {

    const val DEFAULT_LOGIN_FAILED = "Email atau kata sandi salah"
    const val DEFAULT_EMAIL_TAKEN = "Email sudah terdaftar"

    /** Batas atas wajar untuk hitung mundur (server memakai jendela 15 menit = 900 detik). */
    private const val MAX_WAIT_SECONDS = 1800

    fun forLogin(error: ApiError): AuthFeedback {
        if (error is ApiError.Server) {
            when {
                error.httpCode == 401 -> {
                    val msg = error.serverMessage.ifBlank { DEFAULT_LOGIN_FAILED }
                    return AuthFeedback(msg, mapOf(AuthField.PASSWORD to msg))
                }
                error.httpCode == 429 -> {
                    val seconds = retryAfterSeconds(error)
                    val msg = if (seconds != null) {
                        "Terlalu banyak percobaan masuk. Silakan coba lagi dalam ${waitText(seconds)}."
                    } else {
                        error.userMessage()
                    }
                    return AuthFeedback(msg, emptyMap(), seconds)
                }
                error.isValidation -> return validation(error)
            }
        }
        return AuthFeedback(error.userMessage())
    }

    fun forRegister(error: ApiError): AuthFeedback {
        if (error is ApiError.Server) {
            when {
                error.httpCode == 409 -> {
                    val msg = error.fieldErrors["email"] ?: error.serverMessage.ifBlank { DEFAULT_EMAIL_TAKEN }
                    return AuthFeedback(msg, mapOf(AuthField.EMAIL to msg))
                }
                error.httpCode == 429 -> {
                    val seconds = retryAfterSeconds(error)
                    val msg = if (seconds != null) {
                        "Terlalu banyak percobaan. Silakan coba lagi dalam ${waitText(seconds)}."
                    } else {
                        error.userMessage()
                    }
                    return AuthFeedback(msg, emptyMap(), seconds)
                }
                error.isValidation -> return validation(error)
            }
        }
        return AuthFeedback(error.userMessage())
    }

    private fun validation(error: ApiError.Server): AuthFeedback {
        val fields = HashMap<AuthField, String>()
        for ((key, text) in error.fieldErrors) {
            when (key) {
                "name" -> fields[AuthField.NAME] = text
                "email" -> fields[AuthField.EMAIL] = text
                "password" -> fields[AuthField.PASSWORD] = text
            }
        }
        val msg = error.serverMessage.ifBlank { "Data belum sesuai. Periksa kembali isian Anda." }
        return AuthFeedback(msg, fields)
    }

    /** Membaca errors.retryAfterSeconds (server mengirimnya sebagai teks, mis. "900"). */
    fun retryAfterSeconds(error: ApiError.Server): Int? =
        error.fieldErrors["retryAfterSeconds"]?.trim()?.toIntOrNull()
            ?.takeIf { it > 0 }
            ?.coerceAtMost(MAX_WAIT_SECONDS)

    /** 1 -> "1 detik", 90 -> "1 menit 30 detik", 900 -> "15 menit". */
    fun waitText(seconds: Int): String {
        val s = seconds.coerceAtLeast(1)
        val m = s / 60
        val r = s % 60
        return when {
            m == 0 -> "$r detik"
            r == 0 -> "$m menit"
            else -> "$m menit $r detik"
        }
    }

    /** 270 -> "4:30", untuk teks tombol saat hitung mundur. */
    fun countdownClock(seconds: Int): String {
        val s = seconds.coerceAtLeast(0)
        val r = s % 60
        return "${s / 60}:${if (r < 10) "0$r" else "$r"}"
    }
}
