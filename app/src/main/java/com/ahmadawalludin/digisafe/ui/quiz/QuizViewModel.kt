package com.ahmadawalludin.digisafe.ui.quiz

import androidx.lifecycle.ViewModel
import com.ahmadawalludin.digisafe.data.quiz.Quiz
import com.ahmadawalludin.digisafe.data.quiz.QuizResult

/**
 * Menyimpan kuis yang sedang dikerjakan: jawaban dan nomor pertanyaan.
 * Dibuat per Activity, jadi jawaban tetap ada saat layar diputar.
 * (Jika aplikasi dimatikan sistem di tengah kuis, kuis dimulai ulang.)
 */
class QuizViewModel : ViewModel() {

    var quizId: String? = null
        private set
    var answers: IntArray = IntArray(0)
        private set
    var currentIndex: Int = 0

    /** Hasil terakhir untuk halaman hasil. */
    var result: QuizResult? = null
    var previousBest: Int? = null
    var savedBest: Int = 0

    fun start(quiz: Quiz) {
        quizId = quiz.id
        answers = IntArray(quiz.questions.size) { -1 }
        currentIndex = 0
        result = null
        previousBest = null
        savedBest = 0
    }
}
