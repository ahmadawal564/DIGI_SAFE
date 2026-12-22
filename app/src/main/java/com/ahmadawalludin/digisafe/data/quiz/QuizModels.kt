package com.ahmadawalludin.digisafe.data.quiz

import androidx.annotation.DrawableRes

/** Satu pertanyaan pilihan ganda dengan empat pilihan. */
data class QuizQuestion(
    val id: String,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

/** Satu kuis = satu kategori materi. [id] sama dengan ID kategori. */
data class Quiz(
    val id: String,
    val title: String,
    val description: String,
    @DrawableRes val iconRes: Int,
    val questions: List<QuizQuestion>
)

/** Hasil satu pertanyaan. [selectedIndex] = -1 jika tidak dijawab. */
data class QuizItemResult(
    val question: QuizQuestion,
    val selectedIndex: Int
) {
    val isAnswered: Boolean get() = selectedIndex >= 0
    val isCorrect: Boolean get() = selectedIndex == question.correctIndex
}

data class QuizResult(
    val quizId: String,
    val items: List<QuizItemResult>,
    val correct: Int,
    val wrong: Int,
    val unanswered: Int,
    /** Nilai 0 sampai 100. */
    val score: Int
)
