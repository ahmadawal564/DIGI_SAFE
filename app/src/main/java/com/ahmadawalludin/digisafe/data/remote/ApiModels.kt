package com.ahmadawalludin.digisafe.data.remote

/*
 * Bentuk data (DTO) untuk berbicara dengan DIGI SAFE API (ZIP 12A).
 * Nama kolom sama persis dengan JSON dari server PHP. Jangan diubah sembarangan.
 *
 * Semua kolom balasan diberi nilai awal agar Gson tidak menghasilkan null
 * untuk tipe non-null saat server tidak mengirim kolom tersebut.
 */

/** Pembungkus semua balasan server: {"success":..,"message":..,"data":..,"errors":..}. */
data class ApiEnvelope<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null,
    /** Hanya ada pada balasan gagal 4xx tertentu: nama kolom -> pesan. */
    val errors: Map<String, String>? = null
)

/** Untuk balasan yang datanya objek kosong `{}` (health/db, logout). */
class EmptyData

// ---------- Akun ----------

data class UserDto(
    val id: Int = 0,
    val name: String = "",
    val email: String = ""
)

data class RegisterRequest(val name: String, val email: String, val password: String)

data class LoginRequest(val email: String, val password: String)

data class RegisterData(val user: UserDto = UserDto())

data class LoginData(
    /** Token 64 karakter. Disimpan hanya lewat TokenStore (DataStore). */
    val token: String = "",
    /** Waktu kedaluwarsa (UTC), contoh 2027-01-08T16:56:38Z. Yang menentukan tetap server. */
    val expiresAt: String = "",
    val user: UserDto = UserDto()
)

data class MeData(val user: UserDto = UserDto())

data class HealthData(
    val service: String = "",
    val version: String = "",
    val php: String = ""
)

// ---------- Progres materi ----------

data class ProgressListData(val completed: List<String> = emptyList())

data class ProgressSetRequest(val completed: Boolean)

data class ProgressSetData(
    val materialId: String = "",
    val completed: Boolean = false
)

// ---------- Kuis ----------

/** selectedIndex null = tidak dijawab (di aplikasi: -1). Gson tidak menulis kolom null; server menerimanya sebagai null. */
data class QuizAnswerDto(
    val questionId: String = "",
    val selectedIndex: Int? = null
)

data class QuizAttemptRequest(
    val clientUuid: String,
    val quizId: String,
    val score: Int,
    val correct: Int,
    val total: Int,
    val takenAtMs: Long,
    val answers: List<QuizAnswerDto>
)

data class QuizAttemptDto(
    val id: Long = 0,
    val clientUuid: String = "",
    val quizId: String = "",
    val score: Int = 0,
    val correct: Int = 0,
    val total: Int = 0,
    val takenAtMs: Long = 0,
    val answers: List<QuizAnswerDto> = emptyList()
)

data class QuizAttemptData(val attempt: QuizAttemptDto = QuizAttemptDto())

data class QuizAttemptListData(val attempts: List<QuizAttemptDto> = emptyList())

data class QuizSummaryItemDto(
    val quizId: String = "",
    val attempts: Int = 0,
    val bestScore: Int = 0,
    val lastScore: Int = 0
)

data class QuizSummaryData(val quizzes: List<QuizSummaryItemDto> = emptyList())

// ---------- Simulasi ----------

data class SimulationAttemptRequest(
    val clientUuid: String,
    val scenarioId: String,
    val score: Int,
    val safe: Int,
    val fair: Int,
    val risky: Int,
    val takenAtMs: Long,
    val choices: List<Int>
)

data class SimulationAttemptDto(
    val id: Long = 0,
    val clientUuid: String = "",
    val scenarioId: String = "",
    val score: Int = 0,
    val safe: Int = 0,
    val fair: Int = 0,
    val risky: Int = 0,
    val takenAtMs: Long = 0,
    val choices: List<Int> = emptyList()
)

data class SimulationAttemptData(val attempt: SimulationAttemptDto = SimulationAttemptDto())

data class SimulationAttemptListData(val attempts: List<SimulationAttemptDto> = emptyList())

// ---------- Ringkasan profil ----------

/** Angka-angka untuk statistik Profil dan InsightLogic.badges(). Nilai terbaik null = belum pernah mengerjakan. */
data class ProfileSummaryData(
    val user: UserDto = UserDto(),
    val materialsCompleted: Int = 0,
    val materialsTotal: Int = 0,
    val quizzesDone: Int = 0,
    val bestQuizScore: Int? = null,
    val quizAttempts: Int = 0,
    val simulationsDone: Int = 0,
    val bestSimulationScore: Int? = null,
    val simulationAttempts: Int = 0
)
