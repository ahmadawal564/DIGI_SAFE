package com.ahmadawalludin.digisafe.data.quiz

/** Penilaian kuis. Kotlin murni (tanpa Android) agar mudah diuji. */
object QuizScoring {

    enum class Verdict { EXCELLENT, GOOD, NEEDS_PRACTICE }

    /** Nilai 0..100, dibulatkan ke bilangan bulat terdekat. */
    fun score(correct: Int, total: Int): Int {
        if (total <= 0) return 0
        val safe = correct.coerceIn(0, total)
        return (safe * 100 + total / 2) / total
    }

    fun verdict(score: Int): Verdict = when {
        score >= 80 -> Verdict.EXCELLENT
        score >= 60 -> Verdict.GOOD
        else -> Verdict.NEEDS_PRACTICE
    }

    /**
     * Menilai jawaban. [answers] berisi indeks pilihan per pertanyaan (-1 = belum dijawab).
     * Pertanyaan yang belum dijawab dihitung salah.
     */
    fun evaluate(quiz: Quiz, answers: IntArray): QuizResult {
        val items = quiz.questions.mapIndexed { index, question ->
            QuizItemResult(question, answers.getOrElse(index) { -1 })
        }
        val correct = items.count { it.isCorrect }
        return QuizResult(
            quizId = quiz.id,
            items = items,
            correct = correct,
            wrong = items.size - correct,
            unanswered = items.count { !it.isAnswered },
            score = score(correct, items.size)
        )
    }
}
