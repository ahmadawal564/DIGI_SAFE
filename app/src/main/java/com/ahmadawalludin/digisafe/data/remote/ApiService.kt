package com.ahmadawalludin.digisafe.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Semua endpoint DIGI SAFE API ZIP 12A. Alamat relatif terhadap ApiConfig.BASE_URL (".../v1/").
 * Parameter [auth] berisi "Bearer <token>" (dibuat oleh repository).
 * Jangan menambah endpoint yang tidak ada di server.
 */
interface ApiService {

    @GET("health")
    suspend fun health(): Response<ApiEnvelope<HealthData>>

    @GET("health/db")
    suspend fun healthDb(): Response<ApiEnvelope<EmptyData>>

    // ---- Akun ----
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiEnvelope<RegisterData>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiEnvelope<LoginData>>

    @POST("auth/logout")
    suspend fun logout(@Header("Authorization") auth: String): Response<ApiEnvelope<EmptyData>>

    @GET("me")
    suspend fun me(@Header("Authorization") auth: String): Response<ApiEnvelope<MeData>>

    // ---- Progres materi ----
    @GET("progress/materials")
    suspend fun progressList(@Header("Authorization") auth: String): Response<ApiEnvelope<ProgressListData>>

    @PUT("progress/materials/{materialId}")
    suspend fun progressSet(
        @Header("Authorization") auth: String,
        @Path("materialId") materialId: String,
        @Body body: ProgressSetRequest
    ): Response<ApiEnvelope<ProgressSetData>>

    // ---- Kuis ----
    @POST("quiz/attempts")
    suspend fun quizCreate(
        @Header("Authorization") auth: String,
        @Body body: QuizAttemptRequest
    ): Response<ApiEnvelope<QuizAttemptData>>

    @GET("quiz/attempts")
    suspend fun quizList(@Header("Authorization") auth: String): Response<ApiEnvelope<QuizAttemptListData>>

    @GET("quiz/attempts/{id}")
    suspend fun quizShow(
        @Header("Authorization") auth: String,
        @Path("id") id: Long
    ): Response<ApiEnvelope<QuizAttemptData>>

    @GET("quiz/summary")
    suspend fun quizSummary(@Header("Authorization") auth: String): Response<ApiEnvelope<QuizSummaryData>>

    // ---- Simulasi ----
    @POST("simulation/attempts")
    suspend fun simulationCreate(
        @Header("Authorization") auth: String,
        @Body body: SimulationAttemptRequest
    ): Response<ApiEnvelope<SimulationAttemptData>>

    @GET("simulation/attempts")
    suspend fun simulationList(@Header("Authorization") auth: String): Response<ApiEnvelope<SimulationAttemptListData>>

    @GET("simulation/attempts/{id}")
    suspend fun simulationShow(
        @Header("Authorization") auth: String,
        @Path("id") id: Long
    ): Response<ApiEnvelope<SimulationAttemptData>>

    // ---- Profil ----
    @GET("profile/summary")
    suspend fun profileSummary(@Header("Authorization") auth: String): Response<ApiEnvelope<ProfileSummaryData>>
}
