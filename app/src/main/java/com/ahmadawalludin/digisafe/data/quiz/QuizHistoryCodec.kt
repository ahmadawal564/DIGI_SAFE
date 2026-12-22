package com.ahmadawalludin.digisafe.data.quiz

/**
 * Format teks sederhana untuk menyimpan riwayat: satu baris per pengerjaan,
 * kolom dipisah "|": id|quizId|waktu|nilai|benar|total|jawaban(dipisah koma).
 * Kotlin murni agar mudah diuji. Baris rusak diabaikan, bukan membuat aplikasi berhenti.
 */
object QuizHistoryCodec {

    private const val SEP = "|"

    fun encode(a: QuizAttempt): String = listOf(
        a.id.toString(), a.quizId, a.timestamp.toString(), a.score.toString(),
        a.correct.toString(), a.total.toString(), a.answers.joinToString(",")
    ).joinToString(SEP)

    fun decode(line: String): QuizAttempt? {
        val p = line.split(SEP)
        if (p.size != 7) return null
        return try {
            val answers = if (p[6].isBlank()) emptyList() else p[6].split(",").map { it.trim().toInt() }
            QuizAttempt(
                id = p[0].toLong(),
                quizId = p[1],
                timestamp = p[2].toLong(),
                score = p[3].toInt(),
                correct = p[4].toInt(),
                total = p[5].toInt(),
                answers = answers
            )
        } catch (e: NumberFormatException) {
            null
        }
    }

    fun encodeAll(list: List<QuizAttempt>): String = list.joinToString("\n") { encode(it) }

    fun decodeAll(text: String?): List<QuizAttempt> =
        text.orEmpty().lines().filter { it.isNotBlank() }.mapNotNull { decode(it) }
}
