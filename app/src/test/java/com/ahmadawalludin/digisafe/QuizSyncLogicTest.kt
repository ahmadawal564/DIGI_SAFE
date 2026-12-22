package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.quiz.QuizAttempt
import com.ahmadawalludin.digisafe.data.remote.ApiEnvelope
import com.ahmadawalludin.digisafe.data.remote.QuizAnswerDto
import com.ahmadawalludin.digisafe.data.remote.QuizAttemptData
import com.ahmadawalludin.digisafe.data.remote.QuizAttemptDto
import com.ahmadawalludin.digisafe.data.sync.QuizSyncLogic
import com.ahmadawalludin.digisafe.data.sync.QuizSyncLogic.Restorable
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Aturan sinkronisasi riwayat kuis: identitas = clientUuid, bukan kuis + waktu. */
class QuizSyncLogicTest {

    private val qids = listOf("phishing_q1", "phishing_q2", "phishing_q3", "phishing_q4")
    private val byQuiz = mapOf("phishing" to qids)
    private val u1 = "11111111-1111-4111-8111-111111111111"
    private val u2 = "22222222-2222-4222-8222-222222222222"
    private val u3 = "33333333-3333-4333-8333-333333333333"

    private fun r(uuid: String, quiz: String = "phishing", at: Long = 1_800_000_000_000L, score: Int = 75) =
        Restorable(uuid, quiz, at, score, 3, 4, listOf(0, 1, -1, 2))

    @Test
    fun toRequest_mapsUnansweredToNull_andKeepsOrderAndUuid() {
        val a = QuizAttempt(5, "phishing", 1_800_000_000_000L, 50, 2, 4, listOf(0, -1, 3, 1))
        val q = QuizSyncLogic.toRequest("AAAAAAAA-AAAA-4AAA-8AAA-AAAAAAAAAAAA", a, qids)!!
        assertEquals("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa", q.clientUuid)
        assertEquals(listOf("phishing_q1", "phishing_q2", "phishing_q3", "phishing_q4"), q.answers.map { it.questionId })
        assertEquals(listOf(0, null, 3, 1), q.answers.map { it.selectedIndex })
        assertEquals(1_800_000_000_000L, q.takenAtMs) // waktu TIDAK diubah
    }

    @Test
    fun toRequest_returnsNull_whenAttemptDoesNotMatchContent() {
        assertNull(QuizSyncLogic.toRequest(u1, QuizAttempt(1, "phishing", 1L, 0, 0, 4, listOf(0, 1)), qids))
        assertNull(QuizSyncLogic.toRequest(u1, QuizAttempt(1, "phishing", 1L, 0, 0, 3, listOf(0, 1, 2)), qids))
        assertNull(QuizSyncLogic.toRequest(u1, QuizAttempt(1, "phishing", 1L, 0, 0, 4, listOf(0, 1, 2, 3)), emptyList()))
    }

    @Test
    fun toRestorable_realServerJson_roundTrips() {
        val json = javaClass.classLoader!!.getResourceAsStream("api/quiz_show.200.json")!!.bufferedReader().readText()
        val type = TypeToken.getParameterized(ApiEnvelope::class.java, QuizAttemptData::class.java).type
        val env: ApiEnvelope<QuizAttemptData> = Gson().fromJson(json, type)
        val dto = env.data!!.attempt
        assertTrue(dto.quizId.isNotEmpty())
        val content = mapOf(dto.quizId to dto.answers.map { it.questionId })
        val back = QuizSyncLogic.toRestorable(dto, content)
        assertNotNull(back)
        assertEquals(dto.clientUuid.lowercase(), back!!.uuid)
        assertEquals(dto.takenAtMs, back.takenAtMs)
        assertEquals(dto.score, back.score)
    }

    @Test
    fun toRestorable_convertsNullToMinusOne_andRejectsMismatch() {
        val dto = QuizAttemptDto(
            id = 9, clientUuid = u1.uppercase(), quizId = "phishing", score = 75, correct = 3, total = 4, takenAtMs = 1_800_000_000_000L,
            answers = listOf(QuizAnswerDto("phishing_q1", 0), QuizAnswerDto("phishing_q2", null), QuizAnswerDto("phishing_q3", 3), QuizAnswerDto("phishing_q4", 1))
        )
        val ok = QuizSyncLogic.toRestorable(dto, byQuiz)!!
        assertEquals(listOf(0, -1, 3, 1), ok.answers)
        assertEquals(u1, ok.uuid)
        // ID soal tidak sesuai urutan
        val swapped = dto.copy(answers = dto.answers.reversed())
        assertNull(QuizSyncLogic.toRestorable(swapped, byQuiz))
        // kuis tidak dikenal / jumlah jawaban berbeda / indeks di luar 0..3
        assertNull(QuizSyncLogic.toRestorable(dto.copy(quizId = "hantu"), byQuiz))
        assertNull(QuizSyncLogic.toRestorable(dto.copy(answers = dto.answers.take(3)), byQuiz))
        assertNull(QuizSyncLogic.toRestorable(dto.copy(answers = dto.answers.map { it.copy(selectedIndex = 9) }), byQuiz))
        assertNull(QuizSyncLogic.toRestorable(dto.copy(clientUuid = ""), byQuiz))
    }

    @Test
    fun selectToRestore_skipsKnownAndPendingUuids_only() {
        val server = listOf(r(u1), r(u2), r(u3))
        val out = QuizSyncLogic.selectToRestore(server, knownUuids = setOf(u1), pendingUuids = setOf(u2))
        assertEquals(listOf(u3), out.map { it.uuid })
    }

    @Test
    fun sameQuizAndTime_butDifferentUuid_areBothRestored() {
        // Koreksi pengguna: kuis dan waktu yang sama TIDAK boleh dianggap duplikat
        val t = 1_800_000_123_456L
        val server = listOf(r(u1, "phishing", t, 100), r(u2, "phishing", t, 25))
        val out = QuizSyncLogic.selectToRestore(server, knownUuids = emptySet(), pendingUuids = emptySet())
        assertEquals(2, out.size)
        assertEquals(setOf(u1, u2), out.map { it.uuid }.toSet())
    }

    @Test
    fun knownUuidIsCaseInsensitive_andDuplicatesInServerListCountOnce() {
        val server = listOf(r(u1), r(u1), r(u2))
        val out = QuizSyncLogic.selectToRestore(server, knownUuids = setOf(u2.uppercase()), pendingUuids = emptySet())
        assertEquals(listOf(u1), out.map { it.uuid })
    }

    @Test
    fun selectToRestore_isOrderedOldestFirst() {
        val out = QuizSyncLogic.selectToRestore(
            listOf(r(u3, at = 3_000_000_000_000L), r(u1, at = 1_000_000_000_000L), r(u2, at = 2_000_000_000_000L)),
            emptySet(), emptySet()
        )
        assertEquals(listOf(u1, u2, u3), out.map { it.uuid })
    }

    @Test
    fun pendingCodec_roundTrip_andIgnoresBrokenEntries() {
        val entries = listOf(QuizSyncLogic.encodePending(1800000000123L, u1.uppercase()), QuizSyncLogic.encodePending(7L, u2))
        assertEquals(mapOf(1800000000123L to u1, 7L to u2), QuizSyncLogic.decodePending(entries))
        val broken = listOf("tanpa_pemisah", "abc|$u1", "5|pendek", "5|$u1|ekstra", "")
        assertTrue(QuizSyncLogic.decodePending(broken).isEmpty())
    }
}
