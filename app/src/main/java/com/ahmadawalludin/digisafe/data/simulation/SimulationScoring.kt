package com.ahmadawalludin.digisafe.data.simulation

/**
 * Penilaian simulasi. Kotlin murni (tanpa Android) agar mudah diuji.
 * Aturan: tiap tahap memberi 2 poin (aman), 1 poin (cukup), atau 0 poin (berisiko).
 * Nilai = poin yang diperoleh / poin maksimum x 100, dibulatkan ke bilangan bulat terdekat.
 */
object SimulationScoring {

    const val MAX_POINTS_PER_STEP = 2

    enum class Verdict { EXCELLENT, GOOD, NEEDS_PRACTICE }

    fun score(points: Int, stepCount: Int): Int {
        if (stepCount <= 0) return 0
        val max = stepCount * MAX_POINTS_PER_STEP
        val safe = points.coerceIn(0, max)
        return (safe * 100 + max / 2) / max
    }

    fun verdict(score: Int): Verdict = when {
        score >= 80 -> Verdict.EXCELLENT
        score >= 60 -> Verdict.GOOD
        else -> Verdict.NEEDS_PRACTICE
    }

    /**
     * Menilai keputusan. [choices] berisi indeks pilihan per tahap.
     * Mengembalikan null bila jumlah pilihan tidak sama dengan jumlah tahap atau ada
     * indeks yang tidak valid (mis. isi skenario berubah), sehingga tidak ada hasil palsu.
     */
    fun evaluate(scenario: SimScenario, choices: List<Int>): SimResult? {
        if (choices.size != scenario.steps.size) return null
        val results = scenario.steps.mapIndexed { index, step ->
            val picked = choices[index]
            if (picked !in step.options.indices) return null
            SimStepResult(step, picked)
        }
        val safe = results.count { it.chosen.level == SimChoice.SAFE }
        val fair = results.count { it.chosen.level == SimChoice.FAIR }
        val risky = results.count { it.chosen.level == SimChoice.RISKY }
        val points = results.sumOf { it.chosen.level.points }
        return SimResult(
            scenarioId = scenario.id,
            steps = results,
            safe = safe,
            fair = fair,
            risky = risky,
            score = score(points, results.size)
        )
    }
}
