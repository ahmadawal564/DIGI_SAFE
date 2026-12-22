package com.ahmadawalludin.digisafe.data.simulation

/**
 * Format teks sederhana untuk riwayat simulasi: satu baris per simulasi, kolom dipisah "|":
 * id|skenarioId|waktu|nilai|aman|cukup|berisiko|pilihan(dipisah koma).
 * Kotlin murni agar mudah diuji. Baris rusak diabaikan, bukan membuat aplikasi berhenti.
 */
object SimulationHistoryCodec {

    private const val SEP = "|"

    fun encode(a: SimAttempt): String = listOf(
        a.id.toString(), a.scenarioId, a.timestamp.toString(), a.score.toString(),
        a.safe.toString(), a.fair.toString(), a.risky.toString(), a.choices.joinToString(",")
    ).joinToString(SEP)

    fun decode(line: String): SimAttempt? {
        val p = line.split(SEP)
        if (p.size != 8) return null
        return try {
            val choices = if (p[7].isBlank()) emptyList() else p[7].split(",").map { it.trim().toInt() }
            SimAttempt(
                id = p[0].toLong(),
                scenarioId = p[1],
                timestamp = p[2].toLong(),
                score = p[3].toInt(),
                safe = p[4].toInt(),
                fair = p[5].toInt(),
                risky = p[6].toInt(),
                choices = choices
            )
        } catch (e: NumberFormatException) {
            null
        }
    }

    fun encodeAll(list: List<SimAttempt>): String = list.joinToString("\n") { encode(it) }

    fun decodeAll(text: String?): List<SimAttempt> =
        text.orEmpty().lines().filter { it.isNotBlank() }.mapNotNull { decode(it) }
}
