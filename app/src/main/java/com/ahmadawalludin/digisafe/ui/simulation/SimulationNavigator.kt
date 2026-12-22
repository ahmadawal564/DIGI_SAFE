package com.ahmadawalludin.digisafe.ui.simulation

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.simulation.SimulationRepository

const val ARG_SCENARIO_ID = "scenarioId"
const val ARG_SIM_ATTEMPT_ID = "attemptId"

private fun slideOptions(): NavOptions.Builder = NavOptions.Builder()
    .setEnterAnim(R.anim.ds_slide_in_right)
    .setExitAnim(R.anim.ds_slide_out_left)
    .setPopEnterAnim(R.anim.ds_slide_in_left)
    .setPopExitAnim(R.anim.ds_slide_out_right)

/** Memulai simulasi baru. [fromResult] = true saat menekan "Ulangi Simulasi" di halaman hasil. */
fun Fragment.startSimulation(scenarioId: String, fromResult: Boolean = false) {
    val scenario = SimulationRepository.scenarioById(scenarioId) ?: return
    val nav = findNavController()
    val expected = if (fromResult) R.id.simResultFragment else R.id.simulationFragment
    if (nav.currentDestination?.id != expected) return

    ViewModelProvider(requireActivity())[SimulationViewModel::class.java].start(scenario)
    val options = slideOptions()
    if (fromResult) options.setPopUpTo(R.id.simResultFragment, true)
    nav.navigate(R.id.simPlayFragment, bundleOf(ARG_SCENARIO_ID to scenarioId), options.build())
}

/** Berpindah dari pengerjaan ke hasil. Halaman pengerjaan dikeluarkan dari tumpukan. */
fun Fragment.showSimulationResult() {
    val nav = findNavController()
    if (nav.currentDestination?.id != R.id.simPlayFragment) return
    val options = slideOptions().setPopUpTo(R.id.simPlayFragment, true).build()
    nav.navigate(R.id.simResultFragment, null, options)
}

/** Dari katalog Simulasi ke Riwayat Simulasi. */
fun Fragment.openSimulationHistory() {
    val nav = findNavController()
    if (nav.currentDestination?.id != R.id.simulationFragment) return
    nav.navigate(R.id.simHistoryFragment, null, slideOptions().build())
}

/** Dari katalog Simulasi ke Rekap Simulasi. */
fun Fragment.openSimulationRecap() {
    val nav = findNavController()
    if (nav.currentDestination?.id != R.id.simulationFragment) return
    nav.navigate(R.id.simRecapFragment, null, slideOptions().build())
}

/** Dari Riwayat Simulasi ke detail satu simulasi. */
fun Fragment.openSimulationDetail(attemptId: Long) {
    val nav = findNavController()
    if (nav.currentDestination?.id != R.id.simHistoryFragment) return
    nav.navigate(R.id.simHistoryDetailFragment, bundleOf(ARG_SIM_ATTEMPT_ID to attemptId), slideOptions().build())
}
