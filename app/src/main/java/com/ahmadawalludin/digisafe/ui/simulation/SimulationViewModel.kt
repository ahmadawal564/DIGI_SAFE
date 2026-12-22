package com.ahmadawalludin.digisafe.ui.simulation

import androidx.lifecycle.ViewModel
import com.ahmadawalludin.digisafe.data.simulation.SimResult
import com.ahmadawalludin.digisafe.data.simulation.SimScenario

/**
 * Menyimpan simulasi yang sedang berjalan: pilihan per tahap dan nomor tahap.
 * Dibuat per Activity, jadi keputusan tetap ada saat layar diputar.
 * (Jika aplikasi dimatikan sistem di tengah simulasi, simulasi dimulai ulang.)
 */
class SimulationViewModel : ViewModel() {

    var scenarioId: String? = null
        private set

    /** Indeks pilihan per tahap; -1 = belum dipilih. */
    var choices: IntArray = IntArray(0)
        private set

    var stepIndex: Int = 0

    /** Hasil terakhir untuk halaman hasil. */
    var result: SimResult? = null

    /** Mencegah hasil yang sama tersimpan dua kali (mis. tombol ditekan dua kali). */
    var saved: Boolean = false

    fun start(scenario: SimScenario) {
        scenarioId = scenario.id
        choices = IntArray(scenario.steps.size) { -1 }
        stepIndex = 0
        result = null
        saved = false
    }
}
