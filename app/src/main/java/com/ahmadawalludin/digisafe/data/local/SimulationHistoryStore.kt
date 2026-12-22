package com.ahmadawalludin.digisafe.data.local

import android.content.Context
import com.ahmadawalludin.digisafe.data.simulation.SimAttempt
import com.ahmadawalludin.digisafe.data.simulation.SimResult
import com.ahmadawalludin.digisafe.data.simulation.SimulationHistoryCodec

/**
 * Menyimpan SETIAP simulasi yang selesai sebagai riwayat baru (tidak menimpa yang lama),
 * di perangkat ini dan terpisah per akun yang sedang masuk (kunci memakai email akun,
 * sama seperti riwayat kuis). Batas 500 simulasi per akun; yang paling lama dibuang bila lewat.
 * ZIP 12F: penyinkronan ke server dilakukan oleh SimulationSyncer; berkas ini tetap menjadi sumber data layar.
 * Penulisan dikunci ([LOCK]) agar klik pengguna dan pemulihan dari server tidak saling menimpa.
 */
class SimulationHistoryStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val session = SessionManager(appContext)

    private fun currentOwner(): String = session.email?.lowercase() ?: "tamu"
    private fun keyFor(owner: String): String = "history_$owner"

    private fun load(owner: String): List<SimAttempt> =
        SimulationHistoryCodec.decodeAll(prefs.getString(keyFor(owner), null))

    /** Semua riwayat akun ini, urutan penyimpanan. Urutkan sendiri bila perlu. */
    fun all(): List<SimAttempt> = load(currentOwner())

    fun byId(id: Long): SimAttempt? = load(currentOwner()).firstOrNull { it.id == id }

    /** ZIP 12F: untuk akun tertentu (email huruf kecil). */
    fun allFor(email: String): List<SimAttempt> = load(email.lowercase())

    fun byIdFor(email: String, id: Long): SimAttempt? = load(email.lowercase()).firstOrNull { it.id == id }

    fun add(result: SimResult, timestamp: Long): SimAttempt =
        addFor(
            currentOwner(), result.scenarioId, timestamp, result.score,
            result.safe, result.fair, result.risky, result.steps.map { it.selectedIndex }
        )

    /** ZIP 12F: menambah simulasi untuk akun tertentu. Selalu menambah baris baru dengan ID lokal unik. */
    fun addFor(
        owner: String,
        scenarioId: String,
        timestamp: Long,
        score: Int,
        safe: Int,
        fair: Int,
        risky: Int,
        choices: List<Int>
    ): SimAttempt = synchronized(LOCK) {
        val existing = load(owner)
        // ID selalu unik dan naik, walau dua simulasi selesai di milidetik yang sama
        val id = maxOf(timestamp, (existing.maxOfOrNull { it.id } ?: 0L) + 1L)
        val attempt = SimAttempt(id, scenarioId, timestamp, score, safe, fair, risky, choices)
        val updated = (existing + attempt).sortedBy { it.id }.takeLast(MAX_ENTRIES)
        prefs.edit().putString(keyFor(owner), SimulationHistoryCodec.encodeAll(updated)).apply()
        attempt
    }

    companion object {
        /** Mengunci perubahan riwayat simulasi (dipakai bersama oleh pencatatan hasil dan pemulihan dari server). */
        val LOCK = Any()
        private const val FILE_NAME = "digisafe_sim_history"
        private const val MAX_ENTRIES = 500
    }
}
