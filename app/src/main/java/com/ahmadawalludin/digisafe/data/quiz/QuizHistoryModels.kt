package com.ahmadawalludin.digisafe.data.quiz

/**
 * Satu pengerjaan kuis yang tersimpan sebagai riwayat.
 * [answers] = indeks pilihan per pertanyaan (-1 = tidak dijawab), urut sesuai soal.
 */
data class QuizAttempt(
    val id: Long,
    val quizId: String,
    val timestamp: Long,
    val score: Int,
    val correct: Int,
    val total: Int,
    val answers: List<Int>
)

/** Satu baris di daftar riwayat. */
sealed interface HistoryItem {

    /** Pengerjaan yang tercatat lengkap (bisa dibuka detailnya). */
    data class Detailed(val attempt: QuizAttempt) : HistoryItem

    /**
     * Pengerjaan dari sebelum fitur riwayat ada (ZIP 07). Waktu dan jawabannya tidak pernah
     * disimpan, jadi tidak bisa dibuka. [lastScore] hanya ada jika belum ada riwayat rinci.
     */
    data class Legacy(
        val quizId: String,
        val count: Int,
        val lastScore: Int?,
        val bestScore: Int
    ) : HistoryItem
}

/** Ringkasan untuk halaman Rekap. Nilai null = belum ada data. */
data class QuizRecap(
    val totalAttempts: Int,
    val quizzesDone: Int,
    val quizzesTotal: Int,
    val averageScore: Int?,
    val bestScore: Int?,
    val topQuizId: String?,
    val bestByQuiz: Map<String, Int>
)
