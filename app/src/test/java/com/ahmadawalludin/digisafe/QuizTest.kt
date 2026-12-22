package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.quiz.Quiz
import com.ahmadawalludin.digisafe.data.quiz.QuizQuestion
import com.ahmadawalludin.digisafe.data.quiz.QuizRepository
import com.ahmadawalludin.digisafe.data.quiz.QuizScoring
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizTest {

    private fun fakeQuiz(): Quiz {
        val questions = (0 until 4).map { i ->
            QuizQuestion("q$i", "Soal $i", listOf("a", "b", "c", "d"), correctIndex = 1, explanation = "x")
        }
        return Quiz("t", "Kuis T", "desk", 0, questions)
    }

    @Test
    fun nilai() {
        assertEquals(0, QuizScoring.score(0, 4))
        assertEquals(75, QuizScoring.score(3, 4))
        assertEquals(100, QuizScoring.score(4, 4))
        assertEquals(33, QuizScoring.score(1, 3))
        assertEquals(67, QuizScoring.score(2, 3))
        assertEquals(0, QuizScoring.score(5, 0))
        assertEquals(100, QuizScoring.score(9, 4))
    }

    @Test
    fun keterangan() {
        assertEquals(QuizScoring.Verdict.EXCELLENT, QuizScoring.verdict(80))
        assertEquals(QuizScoring.Verdict.GOOD, QuizScoring.verdict(79))
        assertEquals(QuizScoring.Verdict.GOOD, QuizScoring.verdict(60))
        assertEquals(QuizScoring.Verdict.NEEDS_PRACTICE, QuizScoring.verdict(59))
    }

    @Test
    fun evaluasiJawaban() {
        val result = QuizScoring.evaluate(fakeQuiz(), intArrayOf(1, 1, 0, -1))
        assertEquals(2, result.correct)
        assertEquals(2, result.wrong)
        assertEquals(1, result.unanswered)
        assertEquals(50, result.score)
        assertTrue(result.items[0].isCorrect)
        assertTrue(!result.items[3].isAnswered)
    }

    @Test
    fun jawabanKurangPanjangDianggapKosong() {
        val result = QuizScoring.evaluate(fakeQuiz(), intArrayOf(1))
        assertEquals(1, result.correct)
        assertEquals(3, result.unanswered)
    }

    @Test
    fun isiKuisLayak() {
        assertEquals(5, QuizRepository.quizzes.size)
        for (quiz in QuizRepository.quizzes) {
            assertTrue(quiz.id, quiz.questions.size >= 3)
            for (q in quiz.questions) {
                assertEquals(q.id, 4, q.options.size)
                assertEquals(q.id, 4, q.options.toSet().size)
                assertTrue(q.id, q.correctIndex in 0..3)
                assertTrue(q.id, q.text.length > 20 && q.explanation.length > 20)
            }
        }
        val ids = QuizRepository.quizzes.flatMap { it.questions }.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun jawabanBenarTidakSelaluDiPosisiYangSama() {
        val positions = QuizRepository.quizzes.flatMap { it.questions }.map { it.correctIndex }.toSet()
        assertTrue(positions.size >= 3)
    }

    @Test
    fun cariById() {
        assertNotNull(QuizRepository.quizById("phishing"))
        assertNull(QuizRepository.quizById("tidak_ada"))
        assertNull(QuizRepository.quizById(null))
    }
}
