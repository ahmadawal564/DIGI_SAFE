package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.remote.ApiEnvelope
import com.ahmadawalludin.digisafe.data.remote.SimulationAttemptDto
import com.ahmadawalludin.digisafe.data.remote.SimulationAttemptListData
import com.ahmadawalludin.digisafe.data.simulation.SimAttempt
import com.ahmadawalludin.digisafe.data.simulation.SimChoice
import com.ahmadawalludin.digisafe.data.simulation.SimulationRepository
import com.ahmadawalludin.digisafe.data.simulation.SimulationScoring
import com.ahmadawalludin.digisafe.data.sync.SimulationSyncLogic
import com.ahmadawalludin.digisafe.data.sync.SimulationSyncLogic.Restorable
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Aturan sinkronisasi riwayat simulasi: identitas = clientUuid, bukan skenario + waktu. */
class SimulationSyncLogicTest {

    private val scenarios = SimulationRepository.scenarios.associateBy { it.id }
    private val sc = scenarios.getValue("phishing_sms")
    private val u1 = "11111111-1111-4111-8111-111111111111"
    private val u2 = "22222222-2222-4222-8222-222222222222"
    private val u3 = "33333333-3333-4333-8333-333333333333"

    private fun safeChoices() = sc.steps.map { s -> s.options.indexOfFirst { it.level == SimChoice.SAFE } }
    private fun riskyChoices() = sc.steps.map { s -> s.options.indexOfFirst { it.level == SimChoice.RISKY } }

    private fun r(uuid: String, at: Long = 1_770_000_000_000L) =
        Restorable(uuid, "phishing_sms", at, 100, 3, 0, 0, safeChoices())

    private fun dto(uuid: String, scenario: String = "phishing_sms", choices: List<Int> = safeChoices(),
                    score: Int = 999, safe: Int = 9, fair: Int = 9, risky: Int = 9) =
        SimulationAttemptDto(1, uuid, scenario, score, safe, fair, risky, 1_770_000_000_000L, choices)

    @Test
    fun toRequest_keepsUuidLowercase_timeUnchanged_andNoUserId() {
        val ch = safeChoices()
        val a = SimAttempt(5, "phishing_sms", 1_770_000_000_000L, 100, 3, 0, 0, ch)
        val q = SimulationSyncLogic.toRequest("AAAAAAAA-AAAA-4AAA-8AAA-AAAAAAAAAAAA", a, sc)!!
        assertEquals("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa", q.clientUuid)
        assertEquals(1_770_000_000_000L, q.takenAtMs)
        assertEquals(ch, q.choices)
        assertEquals(listOf(100, 3, 0, 0), listOf(q.score, q.safe, q.fair, q.risky))
        assertTrue(Gson().toJson(q).lowercase().contains("userid").not())
    }

    @Test
    fun toRequest_null_whenScenarioUnknownOrChoicesInvalid() {
        val a = SimAttempt(5, "phishing_sms", 1L, 100, 3, 0, 0, safeChoices())
        assertNull(SimulationSyncLogic.toRequest(u1, a, null))
        assertNull(SimulationSyncLogic.toRequest(u1, a.copy(choices = listOf(0, 1)), sc))
        assertNull(SimulationSyncLogic.toRequest(u1, a.copy(choices = listOf(0, 1, 7)), sc))
        assertNull(SimulationSyncLogic.toRequest(u1, a.copy(scenarioId = "otp_login"), sc))
    }

    @Test
    fun toRestorable_recomputesScoreAndCounts_fromChoices_ignoringServerNumbers() {
        val ok = SimulationSyncLogic.toRestorable(dto(u1), scenarios)!!
        val expected = SimulationScoring.evaluate(sc, safeChoices())!!
        assertEquals(expected.score, ok.score)
        assertEquals(listOf(3, 0, 0), listOf(ok.safe, ok.fair, ok.risky))
        val bad = SimulationSyncLogic.toRestorable(dto(u2, choices = riskyChoices()), scenarios)!!
        assertEquals(0, bad.score)
        assertEquals(listOf(0, 0, 3), listOf(bad.safe, bad.fair, bad.risky))
    }

    @Test
    fun toRestorable_skips_unknownScenario_badChoices_blankUuid() {
        assertNull(SimulationSyncLogic.toRestorable(dto(u1, scenario = "tidak_ada"), scenarios))
        assertNull(SimulationSyncLogic.toRestorable(dto(u1, choices = listOf(0, 1)), scenarios))
        assertNull(SimulationSyncLogic.toRestorable(dto(u1, choices = listOf(0, 1, 3)), scenarios))
        assertNull(SimulationSyncLogic.toRestorable(dto(u1, choices = listOf(0, 1, -1)), scenarios))
        assertNull(SimulationSyncLogic.toRestorable(dto(""), scenarios))
    }

    @Test
    fun selectToRestore_sameScenarioAndTime_differentUuid_bothRestored() {
        val out = SimulationSyncLogic.selectToRestore(listOf(r(u1), r(u2)), emptySet(), emptySet())
        assertEquals(2, out.size)
    }

    @Test
    fun selectToRestore_skipsKnownAndPending_caseInsensitive() {
        val out = SimulationSyncLogic.selectToRestore(
            listOf(r(u1), r(u2), r(u3)), setOf(u1.uppercase()), setOf(u2)
        )
        assertEquals(listOf(u3), out.map { it.uuid })
    }

    @Test
    fun selectToRestore_duplicateUuidFromServer_takenOnce_andOldestFirst() {
        val out = SimulationSyncLogic.selectToRestore(
            listOf(r(u2, 300), r(u1, 100), r(u1, 100), r(u3, 200)), emptySet(), emptySet()
        )
        assertEquals(listOf(u1, u3, u2), out.map { it.uuid })
    }

    @Test
    fun pending_encodeDecode_roundTrip_andIgnoresBrokenLines() {
        val lines = listOf(SimulationSyncLogic.encodePending(7, u1.uppercase()), "rusak", "x|$u2", "9|pendek")
        assertEquals(mapOf(7L to u1), SimulationSyncLogic.decodePending(lines))
    }

    @Test
    fun realServerFixture_listParsesAndRestores() {
        // bentuk respons sesungguhnya dari SimulationController::list (dibuat dengan kode server yang berjalan)
        val json = """{"success":true,"message":"OK","data":{"attempts":[
          {"id":2,"clientUuid":"$u2","scenarioId":"phishing_sms","score":0,"safe":0,"fair":0,"risky":3,"takenAtMs":1770000000000,"choices":[${riskyChoices().joinToString(",")}]},
          {"id":1,"clientUuid":"$u1","scenarioId":"phishing_sms","score":100,"safe":3,"fair":0,"risky":0,"takenAtMs":1770000000000,"choices":[${safeChoices().joinToString(",")}]}]}}"""
        val type = object : TypeToken<ApiEnvelope<SimulationAttemptListData>>() {}.type
        val env = Gson().fromJson<ApiEnvelope<SimulationAttemptListData>>(json, type)
        val list = env.data!!.attempts
        assertEquals(2, list.size)
        val restored = list.mapNotNull { SimulationSyncLogic.toRestorable(it, scenarios) }
        assertEquals(2, restored.size)
        assertNotNull(restored.firstOrNull { it.uuid == u1 && it.score == 100 })
    }
}
