package com.ahmadawalludin.digisafe.data.simulation

/** Daftar kategori dan skenario simulasi. Data lokal, belum dari server. */
object SimulationRepository {

    val categories: List<SimCategory> get() = SimulationContent.categories

    val scenarios: List<SimScenario> get() = SimulationContent.scenarios

    fun scenarioById(id: String?): SimScenario? = scenarios.firstOrNull { it.id == id }

    fun categoryById(id: String?): SimCategory? = categories.firstOrNull { it.id == id }

    fun scenariosOf(categoryId: String?): List<SimScenario> =
        if (categoryId == null) scenarios else scenarios.filter { it.categoryId == categoryId }
}
