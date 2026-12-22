package com.ahmadawalludin.digisafe.data.local

import android.content.Context

/**
 * Menyimpan status "sudah masuk" di perangkat (SharedPreferences): hanya nama dan email akun.
 *
 * ZIP 12C: sesi dianggap sah hanya jika berasal dari login ke server (penanda server_session).
 * Token login TIDAK disimpan di sini; token ada di DataStore (lihat TokenStore).
 * Kata sandi TIDAK PERNAH disimpan.
 *
 * Sesi demo lama (ZIP 04-11) tidak dianggap akun server: [isLoggedIn] bernilai false sehingga
 * pengguna diminta masuk lagi. Data lokal (progres, kuis, simulasi) tidak disentuh sama sekali;
 * semuanya tersimpan per email, jadi tetap terbaca bila masuk dengan email yang sama.
 */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    val isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false) &&
            prefs.getBoolean(KEY_SERVER_SESSION, false) &&
            !email.isNullOrEmpty()

    /** True bila masih ada sesi demo lama (dari ZIP 04-11) yang belum pernah masuk lewat server. */
    val hasLegacyDemoSession: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false) &&
            !prefs.getBoolean(KEY_SERVER_SESSION, false) &&
            !email.isNullOrEmpty()

    val email: String?
        get() = prefs.getString(KEY_EMAIL, null)

    val name: String?
        get() = prefs.getString(KEY_NAME, null)

    /** Dipanggil setelah Registrasi berhasil di server: mengingat email untuk mengisi halaman Masuk. */
    fun rememberPendingLoginEmail(email: String) {
        prefs.edit().putString(KEY_PENDING_EMAIL, email.trim()).apply()
    }

    /** Mengambil email hasil registrasi sekali saja, untuk mengisi kolom di halaman Masuk. */
    fun consumePendingLoginEmail(): String? {
        val value = prefs.getString(KEY_PENDING_EMAIL, null)
        if (value != null) prefs.edit().remove(KEY_PENDING_EMAIL).apply()
        return value
    }

    /** Dipanggil setelah server menerima login. Nama dan email berasal dari jawaban server. */
    fun loginFromServer(name: String, email: String) {
        val cleanEmail = email.trim().lowercase()
        val cleanName = name.trim().ifEmpty { cleanEmail.substringBefore('@') }
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putBoolean(KEY_SERVER_SESSION, true)
            .putString(KEY_EMAIL, cleanEmail)
            .putString(KEY_NAME, cleanName)
            .apply()
    }

    /** Hanya menghapus status masuk. Data belajar/kuis/simulasi tidak disentuh. */
    fun logout() {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, false)
            .putBoolean(KEY_SERVER_SESSION, false)
            .remove(KEY_EMAIL)
            .remove(KEY_NAME)
            .apply()
    }

    private companion object {
        const val FILE_NAME = "digisafe_session"
        const val KEY_LOGGED_IN = "logged_in"
        const val KEY_SERVER_SESSION = "server_session"
        const val KEY_EMAIL = "email"
        const val KEY_NAME = "name"
        const val KEY_PENDING_EMAIL = "pending_login_email"
    }
}
