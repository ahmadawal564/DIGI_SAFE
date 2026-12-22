package com.ahmadawalludin.digisafe.data.quiz

import com.ahmadawalludin.digisafe.data.local.QuizRecord

/** Logika riwayat dan rekap. Kotlin murni agar mudah diuji. */
object QuizHistoryLogic {

    /**
     * Daftar riwayat: pengerjaan rinci dari yang terbaru, lalu pengerjaan lama (tanpa rincian)
     * dari sebelum fitur riwayat. Tidak ada data yang dibuat-buat: pengerjaan lama hanya
     * ditampilkan dari angka yang memang pernah tersimpan.
     */
    fun buildItems(
        quizIds: List<String>,
        records: Map<String, QuizRecord>,
        history: List<QuizAttempt>
    ): List<HistoryItem> {
        val detailed = history
            .sortedWith(compareByDescending<QuizAttempt> { it.timestamp }.thenByDescending { it.id })
            .map { HistoryItem.Detailed(it) }
        val legacy = quizIds.mapNotNull { id ->
            val record = records[id] ?: return@mapNotNull null
            val detailedCount = history.count { it.quizId == id }
            val missing = record.attempts - detailedCount
            if (missing <= 0) {
                null
            } else {
                HistoryItem.Legacy(
                    quizId = id,
                    count = missing,
                    lastScore = if (detailedCount == 0) record.lastScore else null,
                    bestScore = record.bestScore
                )
            }
        }
        return detailed + legacy
    }

    fun recap(
        quizIds: List<String>,
        records: Map<String, QuizRecord>,
        history: List<QuizAttempt>
    ): QuizRecap {
        var totalAttempts = 0
        var done = 0
        val knownScores = ArrayList<Int>()
        val bestByQuiz = LinkedHashMap<String, Int>()

        for (id in quizIds) {
            val record = records[id]
            val own = history.filter { it.quizId == id }
            val attempts = maxOf(record?.attempts ?: 0, own.size)
            if (attempts <= 0) continue
            done++
            totalAttempts += attempts
            knownScores.addAll(own.map { it.score })
            // Tanpa riwayat rinci, hanya nilai terakhir yang diketahui
            if (own.isEmpty() && record != null) knownScores.add(record.lastScore)
            bestByQuiz[id] = maxOf(record?.bestScore ?: 0, own.maxOfOrNull { it.score } ?: 0)
        }

        val average = if (knownScores.isEmpty()) null
        else (knownScores.sum() + knownScores.size / 2) / knownScores.size
        val top = bestByQuiz.entries.maxByOrNull { it.value }
        return QuizRecap(
            totalAttempts = totalAttempts,
            quizzesDone = done,
            quizzesTotal = quizIds.size,
            averageScore = average,
            bestScore = top?.value,
            topQuizId = top?.key,
            bestByQuiz = bestByQuiz
        )
    }
}
