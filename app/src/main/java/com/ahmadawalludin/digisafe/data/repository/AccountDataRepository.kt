package com.ahmadawalludin.digisafe.data.repository

import com.ahmadawalludin.digisafe.data.remote.ApiResult
import com.ahmadawalludin.digisafe.data.remote.ApiService
import com.ahmadawalludin.digisafe.data.remote.ProfileSummaryData
import com.ahmadawalludin.digisafe.data.remote.ProgressSetRequest
import com.ahmadawalludin.digisafe.data.remote.QuizAttemptDto
import com.ahmadawalludin.digisafe.data.remote.QuizAttemptRequest
import com.ahmadawalludin.digisafe.data.remote.QuizSummaryItemDto
import com.ahmadawalludin.digisafe.data.remote.SimulationAttemptDto
import com.ahmadawalludin.digisafe.data.remote.SimulationAttemptRequest
import com.ahmadawalludin.digisafe.data.remote.TokenStore

/**
 * Data milik akun yang sedang masuk: progres materi, riwayat kuis, riwayat simulasi, ringkasan profil.
 * Server menentukan pemilik data dari token, jadi tidak ada user id yang dikirim dari aplikasi.
 * ZIP 12B: belum dipakai layar mana pun dan belum menyentuh data lokal (penyambungan di ZIP 12D dst.).
 */
class AccountDataRepository(
    private val api: ApiService,
    private val tokens: TokenStore
) {

    // ---- Progres materi ----
    suspend fun completedMaterials(): ApiResult<List<String>> =
        tokens.authorized { api.progressList(it) }.map { it.completed }

    suspend fun setMaterialCompleted(materialId: String, completed: Boolean): ApiResult<Boolean> =
        tokens.authorized { api.progressSet(it, materialId, ProgressSetRequest(completed)) }.map { it.completed }

    // ---- Kuis ----
    /** Mengirim satu pengerjaan. clientUuid yang sama tidak akan menggandakan data di server. */
    suspend fun saveQuizAttempt(request: QuizAttemptRequest): ApiResult<QuizAttemptDto> =
        tokens.authorized { api.quizCreate(it, request) }.map { it.attempt }

    suspend fun quizAttempts(): ApiResult<List<QuizAttemptDto>> =
        tokens.authorized { api.quizList(it) }.map { it.attempts }

    suspend fun quizAttempt(id: Long): ApiResult<QuizAttemptDto> =
        tokens.authorized { api.quizShow(it, id) }.map { it.attempt }

    suspend fun quizSummary(): ApiResult<List<QuizSummaryItemDto>> =
        tokens.authorized { api.quizSummary(it) }.map { it.quizzes }

    // ---- Simulasi ----
    suspend fun saveSimulationAttempt(request: SimulationAttemptRequest): ApiResult<SimulationAttemptDto> =
        tokens.authorized { api.simulationCreate(it, request) }.map { it.attempt }

    suspend fun simulationAttempts(): ApiResult<List<SimulationAttemptDto>> =
        tokens.authorized { api.simulationList(it) }.map { it.attempts }

    suspend fun simulationAttempt(id: Long): ApiResult<SimulationAttemptDto> =
        tokens.authorized { api.simulationShow(it, id) }.map { it.attempt }

    // ---- Profil ----
    suspend fun profileSummary(): ApiResult<ProfileSummaryData> =
        tokens.authorized { api.profileSummary(it) }
}
