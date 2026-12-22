package com.ahmadawalludin.digisafe.data.simulation

/** Logika riwayat dan rekap simulasi. Kotlin murni (tanpa Android) agar mudah diuji. */
object SimulationLogic {

    /** Terbaru di atas. Bila waktunya sama, ID yang lebih besar (lebih baru disimpan) di atas. */
    fun newestFirst(history: List<SimAttempt>): List<SimAttempt> =
        history.sortedWith(compareByDescending<SimAttempt> { it.timestamp }.thenByDescending { it.id })

    /** Nilai terbaik per skenario. Skenario yang belum pernah dikerjakan tidak ada di peta. */
    fun bestByScenario(history: List<SimAttempt>): Map<String, Int> =
        history.groupBy { it.scenarioId }.mapValues { (_, list) -> list.maxOf { it.score } }

    fun countByScenario(history: List<SimAttempt>): Map<String, Int> =
        history.groupBy { it.scenarioId }.mapValues { (_, list) -> list.size }

    /**
     * Rekap. Hanya simulasi yang skenarionya masih ada di [scenarios] yang dihitung.
     * Kategori teratas = rata-rata nilai tertinggi; bila sama, kategori yang lebih awal di [categoryIds].
     */
    fun recap(
        scenarios: List<SimScenario>,
        categoryIds: List<String>,
        history: List<SimAttempt>
    ): SimRecap {
        val categoryOf = scenarios.associate { it.id to it.categoryId }
        val valid = history.filter { it.scenarioId in categoryOf }

        val average = if (valid.isEmpty()) null else roundedAverage(valid.map { it.score })
        val best = valid.maxOfOrNull { it.score }

        val averageByCategory = valid
            .groupBy { categoryOf.getValue(it.scenarioId) }
            .mapValues { (_, list) -> roundedAverage(list.map { it.score }) }

        val top = categoryIds
            .filter { it in averageByCategory }
            .maxByOrNull { averageByCategory.getValue(it) }

        return SimRecap(
            totalDone = valid.size,
            scenariosDone = valid.map { it.scenarioId }.distinct().size,
            scenariosTotal = scenarios.size,
            averageScore = average,
            bestScore = best,
            topCategoryId = top,
            topCategoryAverage = top?.let { averageByCategory[it] },
            averageByCategory = averageByCategory,
            safeDecisions = valid.sumOf { it.safe },
            totalDecisions = valid.sumOf { it.safe + it.fair + it.risky }
        )
    }

    private fun roundedAverage(values: List<Int>): Int {
        val n = values.size
        return (values.sum() * 2 + n) / (2 * n)
    }
}
