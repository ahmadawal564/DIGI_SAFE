package com.ahmadawalludin.digisafe.data.repository

import com.ahmadawalludin.digisafe.data.remote.ApiResult
import com.ahmadawalludin.digisafe.data.remote.ApiService
import com.ahmadawalludin.digisafe.data.remote.HealthData
import com.ahmadawalludin.digisafe.data.remote.safeApiCall

/** Pemeriksaan server (tanpa login). Dipakai untuk tes koneksi. */
class HealthRepository(private val api: ApiService) {

    suspend fun checkApi(): ApiResult<HealthData> = safeApiCall { api.health() }

    /** Berhasil jika PHP bisa terhubung ke MySQL dan membaca tabel users. */
    suspend fun checkDatabase(): ApiResult<Unit> = safeApiCall { api.healthDb() }.map { }
}
