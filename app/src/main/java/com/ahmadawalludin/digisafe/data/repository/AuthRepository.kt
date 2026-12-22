package com.ahmadawalludin.digisafe.data.repository

import com.ahmadawalludin.digisafe.data.remote.ApiResult
import com.ahmadawalludin.digisafe.data.remote.ApiService
import com.ahmadawalludin.digisafe.data.remote.LoginData
import com.ahmadawalludin.digisafe.data.remote.LoginRequest
import com.ahmadawalludin.digisafe.data.remote.RegisterRequest
import com.ahmadawalludin.digisafe.data.remote.TokenStore
import com.ahmadawalludin.digisafe.data.remote.UserDto
import com.ahmadawalludin.digisafe.data.remote.safeApiCall

/**
 * Registrasi, login, logout, dan pengecekan akun lewat server.
 * Kata sandi hanya dikirim ke server pada saat itu juga dan tidak disimpan di mana pun.
 * ZIP 12C: dipakai oleh LoginFragment, RegisterFragment, ProfileFragment (keluar), dan MainActivity (cek sesi).
 */
class AuthRepository(
    private val api: ApiService,
    private val tokens: TokenStore
) {

    suspend fun register(name: String, email: String, password: String): ApiResult<UserDto> =
        safeApiCall { api.register(RegisterRequest(name, email, password)) }.map { it.user }

    /** Jika berhasil, token disimpan di DataStore. */
    suspend fun login(email: String, password: String): ApiResult<LoginData> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        val data = result.getOrNull()
        if (data != null) {
            tokens.save(data.token, data.expiresAt)
        }
        return result
    }

    /**
     * Token lokal dihapus LEBIH DULU (selalu berhasil, tidak bergantung jaringan), lalu server
     * diminta mencabut token itu. Jika server tidak terjangkau, hasilnya Failure tetapi pengguna
     * sudah keluar di perangkat ini.
     */
    suspend fun logout(): ApiResult<Unit> {
        val token = tokens.token()
        tokens.clear()
        if (token == null) return ApiResult.Success(Unit)
        return safeApiCall { api.logout("Bearer $token") }.map { }
    }

    /** Memeriksa token masih berlaku di server dan mengambil data akun. */
    suspend fun me(): ApiResult<UserDto> = tokens.authorized { api.me(it) }.map { it.user }

    suspend fun hasToken(): Boolean = tokens.token() != null
}
