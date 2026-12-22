package com.ahmadawalludin.digisafe.data.simulation

import androidx.annotation.DrawableRes

/** Tingkat kesulitan skenario. */
enum class SimDifficulty(val label: String) {
    MUDAH("Mudah"),
    SEDANG("Sedang"),
    SULIT("Sulit")
}

/** Tingkat keamanan sebuah tindakan. [points] dipakai untuk menghitung nilai akhir. */
enum class SimChoice(val points: Int) {
    SAFE(2),
    FAIR(1),
    RISKY(0)
}

/** Satu pilihan tindakan beserta respons kejadian dan penjelasan edukatifnya. */
data class SimOption(
    val text: String,
    val level: SimChoice,
    /** Apa yang terjadi setelah pilihan ini diambil. */
    val response: String,
    /** Mengapa pilihan ini tepat atau berisiko. */
    val explanation: String
)

/**
 * Satu tahap kejadian. [channel], [sender], dan [message] menampilkan pesan, telepon,
 * atau notifikasi tiruan (boleh kosong bila tahap tidak berisi pesan).
 */
data class SimStep(
    val channel: String?,
    val sender: String?,
    val message: String?,
    val situation: String,
    val question: String,
    val options: List<SimOption>
)

data class SimScenario(
    val id: String,
    val categoryId: String,
    val title: String,
    val difficulty: SimDifficulty,
    val intro: String,
    val steps: List<SimStep>
)

data class SimCategory(
    val id: String,
    val name: String,
    val description: String,
    @DrawableRes val iconRes: Int
)

/** Hasil satu tahap: pilihan pengguna ([selectedIndex]) pada [step]. */
data class SimStepResult(
    val step: SimStep,
    val selectedIndex: Int
) {
    val chosen: SimOption get() = step.options[selectedIndex]
    val safest: SimOption get() = step.options.first { it.level == SimChoice.SAFE }
}

data class SimResult(
    val scenarioId: String,
    val steps: List<SimStepResult>,
    val safe: Int,
    val fair: Int,
    val risky: Int,
    /** Nilai 0 sampai 100. */
    val score: Int
)

/** Satu simulasi yang sudah selesai (riwayat). [choices] = indeks pilihan per tahap. */
data class SimAttempt(
    val id: Long,
    val scenarioId: String,
    val timestamp: Long,
    val score: Int,
    val safe: Int,
    val fair: Int,
    val risky: Int,
    val choices: List<Int>
)

/** Rekap seluruh simulasi yang sudah selesai pada satu akun. */
data class SimRecap(
    val totalDone: Int,
    val scenariosDone: Int,
    val scenariosTotal: Int,
    val averageScore: Int?,
    val bestScore: Int?,
    val topCategoryId: String?,
    val topCategoryAverage: Int?,
    /** Rata-rata nilai per kategori yang pernah dikerjakan. */
    val averageByCategory: Map<String, Int>,
    val safeDecisions: Int,
    val totalDecisions: Int
)
