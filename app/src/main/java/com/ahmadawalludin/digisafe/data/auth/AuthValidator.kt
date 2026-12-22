package com.ahmadawalludin.digisafe.data.auth

/** Jenis kesalahan input. Teks pesannya ada di strings_auth.xml (lihat AuthUi.kt). */
enum class AuthError {
    EMAIL_EMPTY,
    EMAIL_INVALID,
    PASSWORD_EMPTY,
    PASSWORD_TOO_SHORT,
    PASSWORD_TOO_LONG,
    PASSWORD_WEAK,
    NAME_EMPTY,
    NAME_TOO_SHORT,
    NAME_TOO_LONG,
    CONFIRM_EMPTY,
    CONFIRM_MISMATCH
}

/**
 * Pemeriksa format input. Kotlin murni (tanpa Android) agar mudah diuji.
 * Ini hanya validasi bentuk input di perangkat, BUKAN pengamanan akun.
 */
object AuthValidator {

    const val MIN_PASSWORD = 8
    const val MAX_PASSWORD = 64
    const val MIN_NAME = 2
    const val MAX_NAME = 50

    private val EMAIL_REGEX =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

    fun validateEmail(email: String): AuthError? {
        val value = email.trim()
        return when {
            value.isEmpty() -> AuthError.EMAIL_EMPTY
            value.contains("..") || !EMAIL_REGEX.matches(value) -> AuthError.EMAIL_INVALID
            else -> null
        }
    }

    /** Saat masuk, kata sandi cukup tidak kosong (aturan kekuatan hanya saat mendaftar). */
    fun validateLoginPassword(password: String): AuthError? =
        if (password.isEmpty()) AuthError.PASSWORD_EMPTY else null

    fun validateNewPassword(password: String): AuthError? = when {
        password.isEmpty() -> AuthError.PASSWORD_EMPTY
        password.length < MIN_PASSWORD -> AuthError.PASSWORD_TOO_SHORT
        password.length > MAX_PASSWORD -> AuthError.PASSWORD_TOO_LONG
        !(password.any { it.isLetter() } && password.any { it.isDigit() }) -> AuthError.PASSWORD_WEAK
        else -> null
    }

    fun validateName(name: String): AuthError? {
        val value = name.trim()
        return when {
            value.isEmpty() -> AuthError.NAME_EMPTY
            value.length < MIN_NAME -> AuthError.NAME_TOO_SHORT
            value.length > MAX_NAME -> AuthError.NAME_TOO_LONG
            else -> null
        }
    }

    fun validateConfirm(password: String, confirm: String): AuthError? = when {
        confirm.isEmpty() -> AuthError.CONFIRM_EMPTY
        confirm != password -> AuthError.CONFIRM_MISMATCH
        else -> null
    }
}
