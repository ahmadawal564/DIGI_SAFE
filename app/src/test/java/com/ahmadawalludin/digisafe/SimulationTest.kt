package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.simulation.SimAttempt
import com.ahmadawalludin.digisafe.data.simulation.SimChoice
import com.ahmadawalludin.digisafe.data.simulation.SimulationHistoryCodec
import com.ahmadawalludin.digisafe.data.simulation.SimulationLogic
import com.ahmadawalludin.digisafe.data.simulation.SimulationRepository
import com.ahmadawalludin.digisafe.data.simulation.SimulationScoring
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulationTest {

    private fun attempt(id: Long, scenario: String, time: Long, score: Int) =
        SimAttempt(id, scenario, time, score, safe = 2, fair = 1, risky = 0, choices = listOf(0, 1, 2))

    @Test
    fun isiMemenuhiSyarat() {
        val scenarios = SimulationRepository.scenarios
        assertTrue(scenarios.size >= 10)
        assertEquals(5, SimulationRepository.categories.size)
        for (category in SimulationRepository.categories) {
            assertTrue(scenarios.count { it.categoryId == category.id } >= 2)
        }
        for (s in scenarios) {
            assertTrue(s.steps.isNotEmpty())
            for (step in s.steps) {
                assertTrue(step.options.size >= 3)
                assertEquals(1, step.options.count { it.level == SimChoice.SAFE })
                assertTrue(step.options.any { it.level == SimChoice.RISKY })
            }
        }
        assertEquals(scenarios.size, scenarios.map { it.id }.toSet().size)
    }

    @Test
    fun nilaiKonsisten() {
        assertEquals(100, SimulationScoring.score(6, 3))
        assertEquals(0, SimulationScoring.score(0, 3))
        assertEquals(50, SimulationScoring.score(3, 3))
        assertEquals(0, SimulationScoring.score(0, 0))
        val s = SimulationRepository.scenarios.first()
        val allSafe = s.steps.map { st -> st.options.indexOfFirst { it.level == SimChoice.SAFE } }
        val result = SimulationScoring.evaluate(s, allSafe)
        assertNotNull(result)
        assertEquals(100, result!!.score)
        assertEquals(s.steps.size, result.safe)
        val allRisky = s.steps.map { st -> st.options.indexOfFirst { it.level == SimChoice.RISKY } }
        assertEquals(0, SimulationScoring.evaluate(s, allRisky)!!.score)
    }

    @Test
    fun evaluasiMenolakDataTidakCocok() {
        val s = SimulationRepository.scenarios.first()
        assertNull(SimulationScoring.evaluate(s, listOf(0)))
        assertNull(SimulationScoring.evaluate(s, List(s.steps.size) { 99 }))
        assertNull(SimulationScoring.evaluate(s, List(s.steps.size) { -1 }))
    }

    @Test
    fun codecBolakBalikDanBarisRusak() {
        val a = attempt(10, "phishing_sms", 1000, 83)
        assertEquals(a, SimulationHistoryCodec.decode(SimulationHistoryCodec.encode(a)))
        val list = listOf(a, attempt(11, "otp_call", 2000, 50))
        assertEquals(list, SimulationHistoryCodec.decodeAll(SimulationHistoryCodec.encodeAll(list)))
        assertNull(SimulationHistoryCodec.decode("rusak"))
        assertEquals(1, SimulationHistoryCodec.decodeAll(SimulationHistoryCodec.encode(a) + "\nsampah\n\n").size)
    }

    @Test
    fun urutanTerbaruDiAtas() {
        val sorted = SimulationLogic.newestFirst(
            listOf(attempt(1, "a", 100, 10), attempt(3, "a", 300, 30), attempt(2, "a", 300, 20))
        )
        assertEquals(listOf(3L, 2L, 1L), sorted.map { it.id })
    }

    @Test
    fun rekapBenar() {
        val scenarios = SimulationRepository.scenarios
        val cats = SimulationRepository.categories.map { it.id }
        val empty = SimulationLogic.recap(scenarios, cats, emptyList())
        assertEquals(0, empty.totalDone)
        assertNull(empty.averageScore)
        assertNull(empty.topCategoryId)

        val history = listOf(
            attempt(1, "phishing_sms", 10, 100),
            attempt(2, "phishing_sms", 20, 50),
            attempt(3, "wifi_cafe", 30, 67),
            attempt(4, "tidak_ada", 40, 100)
        )
        val recap = SimulationLogic.recap(scenarios, cats, history)
        assertEquals(3, recap.totalDone)
        assertEquals(2, recap.scenariosDone)
        assertEquals(72, recap.averageScore) // (100 + 50 + 67) / 3 = 72,33
        assertEquals(100, recap.bestScore)
        assertEquals(75, recap.averageByCategory["phishing"]) // (100 + 50) / 2
        assertEquals("phishing", recap.topCategoryId)
    }
}
