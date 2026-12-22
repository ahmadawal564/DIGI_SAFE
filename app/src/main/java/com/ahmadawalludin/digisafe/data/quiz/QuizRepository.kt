package com.ahmadawalludin.digisafe.data.quiz

import com.ahmadawalludin.digisafe.data.learning.LearningRepository

/** Daftar kuis, satu per kategori materi. Data lokal, belum dari server. */
object QuizRepository {

    val quizzes: List<Quiz> by lazy {
        LearningRepository.categories.mapNotNull { category ->
            QuizContent.questionsByCategory[category.id]?.let { questions ->
                Quiz(
                    id = category.id,
                    title = "Kuis " + category.name,
                    description = category.description,
                    iconRes = category.iconRes,
                    questions = questions
                )
            }
        }
    }

    fun quizById(id: String?): Quiz? = quizzes.firstOrNull { it.id == id }
}
