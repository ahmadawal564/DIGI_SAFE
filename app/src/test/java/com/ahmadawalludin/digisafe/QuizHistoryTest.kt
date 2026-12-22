package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.local.QuizRecord
import com.ahmadawalludin.digisafe.data.quiz.HistoryItem
import com.ahmadawalludin.digisafe.data.quiz.QuizAttempt
import com.ahmadawalludin.digisafe.data.quiz.QuizHistoryCodec
import com.ahmadawalludin.digisafe.data.quiz.QuizHistoryLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizHistoryTest {

    private fun attempt(id: Long, quiz: String, time: Long, score: Int) =
        QuizAttempt(id, quiz, time, score, correct = score / 25, total = 4, answers = listOf(0, 1, -1, 3))

    @Test
    fun codecBolakBalik() {
        val a = attempt(10, "phishing", 1000, 75)
        assertEquals(a, QuizHistoryCodec.decode(QuizHistoryCodec.encode(a)))
        val list = listOf(a, attempt(11, "akun", 2000, 50))
        assertEquals(list, QuizHistoryCodec.decodeAll(QuizHistoryCodec.encodeAll(list)))
    }

    @Test
    fun codecMengabaikanBarisRusak() {
        assertNull(QuizHistoryCodec.decode("rusak"))
        assertNull(QuizHistoryCodec.decode("a|b|c|d|e|f|g"))
        val text = QuizHistoryCodec.encode(attempt(1, "data", 5, 25)) + "\nsampah\n\n"
        assertEquals(1, QuizHistoryCodec.decodeAll(text).size)
        assertEquals(0, QuizHistoryCodec.decodeAll(null).size)
    }

    @Test
    fun riwayatTerbaruDiAtas() {
        val items = QuizHistoryLogic.buildItems(
            listOf("a", "b"), emptyMap(),
            listOf(attempt(1, "a", 100, 50), attempt(2, "b", 300, 75), attempt(3, "a", 200, 100))
        )
        val ids = items.map { (it as HistoryItem.Detailed).attempt.id }
        assertEquals(listOf(2L, 3L, 1L), ids)
    }

    @Test
    fun pengerjaanLamaSebelumRiwayatTidakDipalsukan() {
        val records = mapOf("a" to QuizRecord(bestScore = 80, lastScore = 60, attempts = 3))
        // Belum ada riwayat rinci: satu baris lama, nilai terakhir diketahui
        val only = QuizHistoryLogic.buildItems(listOf("a"), records, emptyList())
        val legacy = only.single() as HistoryItem.Legacy
        assertEquals(3, legacy.count)
        assertEquals(60, legacy.lastScore)
        // Sudah ada 1 riwayat rinci: sisa 2 pengerjaan lama, nilai terakhir lama tidak diketahui
        val mixed = QuizHistoryLogic.buildItems(listOf("a"), records, listOf(attempt(1, "a", 100, 80)))
        assertEquals(2, mixed.size)
        val old = mixed[1] as HistoryItem.Legacy
        assertEquals(2, old.count)
        assertNull(old.lastScore)
        // Semua tercatat rinci: tidak ada baris lama
        val full = QuizHistoryLogic.buildItems(
            listOf("a"), mapOf("a" to QuizRecord(80, 80, 1)), listOf(attempt(1, "a", 100, 80))
        )
        assertEquals(1, full.size)
    }

    @Test
    fun rekap() {
        val records = mapOf(
            "a" to QuizRecord(bestScore = 80, lastScore = 60, attempts = 2),
            "b" to QuizRecord(bestScore = 40, lastScore = 40, attempts = 1)
        )
        val history = listOf(attempt(1, "a", 100, 80), attempt(2, "a", 200, 60))
        val recap = QuizHistoryLogic.recap(listOf("a", "b", "c"), records, history)
        assertEquals(3, recap.totalAttempts)
        assertEquals(2, recap.quizzesDone)
        assertEquals(3, recap.quizzesTotal)
        assertEquals(60, recap.averageScore)
        assertEquals(80, recap.bestScore)
        assertEquals("a", recap.topQuizId)
        assertEquals(setOf("a", "b"), recap.bestByQuiz.keys)
    }

    @Test
    fun rekapKosong() {
        val recap = QuizHistoryLogic.recap(listOf("a", "b"), emptyMap(), emptyList())
        assertEquals(0, recap.totalAttempts)
        assertEquals(0, recap.quizzesDone)
        assertNull(recap.averageScore)
        assertNull(recap.bestScore)
        assertNull(recap.topQuizId)
        assertTrue(recap.bestByQuiz.isEmpty())
    }
}
