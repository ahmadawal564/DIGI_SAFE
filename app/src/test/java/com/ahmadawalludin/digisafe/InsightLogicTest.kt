package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.insight.ActivityKind
import com.ahmadawalludin.digisafe.data.insight.BadgeKind
import com.ahmadawalludin.digisafe.data.insight.InsightLogic
import com.ahmadawalludin.digisafe.data.insight.LearnerLevel
import com.ahmadawalludin.digisafe.data.insight.RelativeTime
import com.ahmadawalludin.digisafe.data.quiz.QuizAttempt
import com.ahmadawalludin.digisafe.data.simulation.SimAttempt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InsightLogicTest {

    private fun quiz(id: Long, ts: Long, score: Int) = QuizAttempt(id, "phishing", ts, score, 0, 4, emptyList())
    private fun sim(id: Long, ts: Long, score: Int) = SimAttempt(id, "wifi_cafe", ts, score, 0, 0, 0, emptyList())

    @Test
    fun recentActivity_mergesAndSortsNewestFirst() {
        val result = InsightLogic.recentActivity(
            listOf(quiz(1, 100, 70), quiz(2, 300, 90)),
            listOf(sim(3, 200, 50)),
            limit = 3
        )
        assertEquals(listOf(300L, 200L, 100L), result.map { it.timestamp })
        assertEquals(ActivityKind.SIMULATION, result[1].kind)
    }

    @Test
    fun recentActivity_respectsLimitAndEmpty() {
        assertTrue(InsightLogic.recentActivity(emptyList(), emptyList(), 3).isEmpty())
        val result = InsightLogic.recentActivity(listOf(quiz(1, 1, 1), quiz(2, 2, 2)), emptyList(), 1)
        assertEquals(1, result.size)
        assertEquals(2L, result[0].timestamp)
    }

    @Test
    fun nextMaterial_firstNotCompleted() {
        val ids = listOf("a", "b", "c")
        assertEquals("a", InsightLogic.nextMaterialId(ids, emptySet()))
        assertEquals("c", InsightLogic.nextMaterialId(ids, setOf("a", "b")))
        assertEquals("b", InsightLogic.nextMaterialId(ids, setOf("a", "c")))
        assertNull(InsightLogic.nextMaterialId(ids, setOf("a", "b", "c")))
        assertNull(InsightLogic.nextMaterialId(emptyList(), emptySet()))
    }

    @Test
    fun relativeTime_buckets() {
        val now = 10L * 24 * 60 * 60 * 1000
        assertEquals(RelativeTime.JustNow, InsightLogic.relativeTime(now, now - 30_000))
        assertEquals(RelativeTime.JustNow, InsightLogic.relativeTime(now, now + 5_000))
        assertEquals(RelativeTime.Minutes(5), InsightLogic.relativeTime(now, now - 5 * 60_000))
        assertEquals(RelativeTime.Hours(2), InsightLogic.relativeTime(now, now - 2 * 3_600_000))
        assertEquals(RelativeTime.Yesterday, InsightLogic.relativeTime(now, now - 30 * 3_600_000))
        assertEquals(RelativeTime.Days(3), InsightLogic.relativeTime(now, now - 3 * 86_400_000))
    }

    @Test
    fun level_thresholds() {
        assertEquals(LearnerLevel.PEMULA, InsightLogic.level(0, 15))
        assertEquals(LearnerLevel.PEMULA, InsightLogic.level(4, 15))
        assertEquals(LearnerLevel.MENENGAH, InsightLogic.level(5, 15))
        assertEquals(LearnerLevel.MENENGAH, InsightLogic.level(8, 15))
        assertEquals(LearnerLevel.MAHIR, InsightLogic.level(9, 15))
        assertEquals(LearnerLevel.MAHIR, InsightLogic.level(14, 15))
        assertEquals(LearnerLevel.AHLI, InsightLogic.level(15, 15))
        assertEquals(LearnerLevel.PEMULA, InsightLogic.level(0, 0))
    }

    @Test
    fun badges_followRealData() {
        val none = InsightLogic.badges(0, 15, 0, null, 0, null)
        assertTrue(none.none { it.unlocked })
        assertEquals(6, none.size)

        val some = InsightLogic.badges(3, 15, 1, 79, 1, 80).associate { it.kind to it.unlocked }
        assertTrue(some.getValue(BadgeKind.PEMULA))
        assertFalse(some.getValue(BadgeKind.PEMBACA))
        assertTrue(some.getValue(BadgeKind.PENJAWAB))
        assertFalse(some.getValue(BadgeKind.TELITI))
        assertTrue(some.getValue(BadgeKind.SIAGA))
        assertTrue(some.getValue(BadgeKind.WASPADA))

        val all = InsightLogic.badges(15, 15, 5, 100, 10, 100)
        assertTrue(all.all { it.unlocked })
    }
}
