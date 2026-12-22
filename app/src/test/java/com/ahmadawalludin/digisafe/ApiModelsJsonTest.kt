package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.remote.ApiEnvelope
import com.ahmadawalludin.digisafe.data.remote.ApiError
import com.ahmadawalludin.digisafe.data.remote.ApiResponseMapper
import com.ahmadawalludin.digisafe.data.remote.EmptyData
import com.ahmadawalludin.digisafe.data.remote.HealthData
import com.ahmadawalludin.digisafe.data.remote.LoginData
import com.ahmadawalludin.digisafe.data.remote.LoginRequest
import com.ahmadawalludin.digisafe.data.remote.MeData
import com.ahmadawalludin.digisafe.data.remote.ProfileSummaryData
import com.ahmadawalludin.digisafe.data.remote.ProgressListData
import com.ahmadawalludin.digisafe.data.remote.ProgressSetData
import com.ahmadawalludin.digisafe.data.remote.ProgressSetRequest
import com.ahmadawalludin.digisafe.data.remote.QuizAnswerDto
import com.ahmadawalludin.digisafe.data.remote.QuizAttemptData
import com.ahmadawalludin.digisafe.data.remote.QuizAttemptListData
import com.ahmadawalludin.digisafe.data.remote.QuizAttemptRequest
import com.ahmadawalludin.digisafe.data.remote.QuizSummaryData
import com.ahmadawalludin.digisafe.data.remote.RegisterData
import com.ahmadawalludin.digisafe.data.remote.SimulationAttemptData
import com.ahmadawalludin.digisafe.data.remote.SimulationAttemptListData
import com.ahmadawalludin.digisafe.data.remote.SimulationAttemptRequest
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Type

/**
 * Menguji bentuk DTO terhadap JSON ASLI yang dikirim server PHP ZIP 12A
 * (berkas contoh di src/test/resources/api, ditangkap dari server uji).
 * Cara Gson membaca di sini sama dengan yang dipakai Retrofit (tipe ApiEnvelope<T>).
 */
class ApiModelsJsonTest {

    private val gson = Gson()

    private fun fixture(name: String): String =
        javaClass.classLoader!!.getResourceAsStream("api/$name")!!.bufferedReader(Charsets.UTF_8).use { it.readText() }

    private fun <T> parse(name: String, dataClass: Class<T>): ApiEnvelope<T> {
        val type: Type = TypeToken.getParameterized(ApiEnvelope::class.java, dataClass).type
        return gson.fromJson(fixture(name), type)
    }

    @Test
    fun health() {
        val e = parse("health.200.json", HealthData::class.java)
        assertTrue(e.success)
        assertEquals("digi-safe-api", e.data!!.service)
        assertEquals("v1", e.data!!.version)
        assertTrue(e.data!!.php.isNotEmpty())
        assertNotNull(parse("health_db.200.json", EmptyData::class.java).data)
        assertNotNull(parse("logout.200.json", EmptyData::class.java).data)
    }

    @Test
    fun registerAndLogin() {
        val reg = parse("register.201.json", RegisterData::class.java).data!!
        assertEquals("Penguji Satu", reg.user.name)
        assertEquals("penguji1@example.com", reg.user.email)
        assertTrue(reg.user.id > 0)
        val login = parse("login.200.json", LoginData::class.java).data!!
        assertEquals(64, login.token.length)
        assertTrue(Regex("""\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z""").matches(login.expiresAt))
        assertEquals("penguji1@example.com", login.user.email)
        assertEquals("Penguji Satu", parse("me.200.json", MeData::class.java).data!!.user.name)
    }

    @Test
    fun errorsAreMappedFromRealResponses() {
        fun err(file: String, code: Int): ApiError.Server =
            ApiResponseMapper.fromHttp<EmptyData>(code, null, fixture(file)).errorOrNull() as ApiError.Server
        assertTrue(err("register_dup.409.json", 409).isConflict)
        assertEquals("Email sudah terdaftar", err("register_dup.409.json", 409).fieldErrors["email"])
        assertTrue(err("register_invalid.422.json", 422).isValidation)
        assertTrue(err("register_invalid.422.json", 422).fieldErrors.containsKey("name"))
        val bad = err("login_bad.401.json", 401)
        assertTrue(bad.isUnauthorized)
        assertEquals("Email atau kata sandi salah", bad.userMessage())
        assertTrue(err("me_noauth.401.json", 401).isUnauthorized)
        assertTrue(err("me_afterlogout.401.json", 401).isUnauthorized)
        assertEquals(404, err("progress_set_unknown.404.json", 404).httpCode)
        assertEquals(404, err("not_found.404.json", 404).httpCode)
        assertEquals(405, err("method_not_allowed.405.json", 405).httpCode)
        assertEquals("score", err("quiz_bad.422.json", 422).fieldErrors.keys.single())
    }

    @Test
    fun progress() {
        assertTrue(parse("progress_empty.200.json", ProgressListData::class.java).data!!.completed.isEmpty())
        assertEquals(listOf("phishing_1"), parse("progress_list.200.json", ProgressListData::class.java).data!!.completed)
        val set = parse("progress_set.200.json", ProgressSetData::class.java).data!!
        assertEquals("phishing_1", set.materialId)
        assertTrue(set.completed)
    }

    @Test
    fun quiz() {
        val a = parse("quiz_create.201.json", QuizAttemptData::class.java).data!!.attempt
        assertEquals("phishing", a.quizId)
        assertEquals(75, a.score)
        assertEquals(3, a.correct)
        assertEquals(4, a.total)
        assertTrue(a.takenAtMs > 1_577_836_800_000L)
        assertEquals(36, a.clientUuid.length)
        assertEquals(listOf("phishing_q1", "phishing_q2", "phishing_q3", "phishing_q4"), a.answers.map { it.questionId })
        assertEquals(listOf<Int?>(0, 1, null, 3), a.answers.map { it.selectedIndex })
        assertEquals(a.id, parse("quiz_create_again.200.json", QuizAttemptData::class.java).data!!.attempt.id)
        assertEquals(a.id, parse("quiz_show.200.json", QuizAttemptData::class.java).data!!.attempt.id)
        assertEquals(1, parse("quiz_list.200.json", QuizAttemptListData::class.java).data!!.attempts.size)
        val s = parse("quiz_summary.200.json", QuizSummaryData::class.java).data!!.quizzes.single()
        assertEquals("phishing", s.quizId)
        assertEquals(1, s.attempts)
        assertEquals(75, s.bestScore)
        assertEquals(75, s.lastScore)
        assertTrue(parse("quiz_summary_empty.200.json", QuizSummaryData::class.java).data!!.quizzes.isEmpty())
    }

    @Test
    fun simulation() {
        val a = parse("sim_create.201.json", SimulationAttemptData::class.java).data!!.attempt
        assertEquals("wifi_cafe", a.scenarioId)
        assertEquals(67, a.score)
        assertEquals(listOf(0, 1, 2), a.choices)
        assertEquals(Triple(1, 1, 1), Triple(a.safe, a.fair, a.risky))
        assertEquals(a.id, parse("sim_show.200.json", SimulationAttemptData::class.java).data!!.attempt.id)
        assertEquals(1, parse("sim_list.200.json", SimulationAttemptListData::class.java).data!!.attempts.size)
    }

    @Test
    fun profileSummary_withAndWithoutActivity() {
        val p = parse("profile.200.json", ProfileSummaryData::class.java).data!!
        assertEquals(1, p.materialsCompleted)
        assertEquals(15, p.materialsTotal)
        assertEquals(1, p.quizzesDone)
        assertEquals(75, p.bestQuizScore)
        assertEquals(1, p.simulationsDone)
        assertEquals(67, p.bestSimulationScore)
        val empty = parse("profile_empty.200.json", ProfileSummaryData::class.java).data!!
        assertEquals(0, empty.materialsCompleted)
        assertNull(empty.bestQuizScore)
        assertNull(empty.bestSimulationScore)
        assertEquals("penguji2@example.com", empty.user.email)
    }

    @Test
    fun requestsSerializeToExactFieldNamesExpectedByServer() {
        assertEquals("""{"email":"a@b.co","password":"rahasia123"}""", gson.toJson(LoginRequest("a@b.co", "rahasia123")))
        assertEquals("""{"completed":true}""", gson.toJson(ProgressSetRequest(true)))
        val quiz = QuizAttemptRequest(
            "3130c7d2-4750-42d1-b27f-e694611da12f", "phishing", 75, 3, 4, 1760000000000L,
            listOf(QuizAnswerDto("phishing_q1", 0), QuizAnswerDto("phishing_q3", null))
        )
        val json = gson.toJson(quiz)
        assertTrue(json.contains(""""clientUuid":"3130c7d2-4750-42d1-b27f-e694611da12f""""))
        assertTrue(json.contains(""""takenAtMs":1760000000000"""))
        assertTrue(json.contains("""{"questionId":"phishing_q1","selectedIndex":0}"""))
        // selectedIndex null: kolom tidak ditulis; server membacanya sebagai "tidak dijawab"
        assertTrue(json.contains("""{"questionId":"phishing_q3"}"""))
        assertFalse(json.contains("null"))
        val sim = gson.toJson(SimulationAttemptRequest("u", "wifi_cafe", 67, 1, 1, 1, 1760000000000L, listOf(0, 1, 2)))
        assertEquals(
            """{"clientUuid":"u","scenarioId":"wifi_cafe","score":67,"safe":1,"fair":1,"risky":1,"takenAtMs":1760000000000,"choices":[0,1,2]}""",
            sim
        )
    }
}
