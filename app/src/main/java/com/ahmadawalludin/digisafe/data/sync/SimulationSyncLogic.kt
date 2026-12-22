package com.ahmadawalludin.digisafe.data.sync

import com.ahmadawalludin.digisafe.data.remote.SimulationAttemptDto
import com.ahmadawalludin.digisafe.data.remote.SimulationAttemptRequest
import com.ahmadawalludin.digisafe.data.simulation.SimAttempt
import com.ahmadawalludin.digisafe.data.simulation.SimScenario
import com.ahmadawalludin.digisafe.data.simulation.SimulationScoring

/**
 * Aturan sinkronisasi riwayat simulasi (ZIP 12F). Kotlin murni (tanpa Android) agar bisa diuji unit.
 *
 * IDENTITAS pengerjaan = clientUuid, BUKAN kombinasi skenario + waktu. Dua pengerjaan berbeda yang kebetulan
 * memiliki skenario dan waktu yang sama tidak pernah dianggap sama.
 */
object SimulationSyncLogic {

    /**
     * Pengerjaan dari server yang sudah divalidasi dan DIHITUNG ULANG di aplikasi dari [choices]
     * memakai SimulationScoring.evaluate. [uuid] selalu huruf kecil.
     */
    data class Restorable(
        val uuid: String,
        val scenarioId: String,
        val takenAtMs: Long,
        val score: Int,
        val safe: Int,
        val fair: Int,
        val risky: Int,
        val choices: List<Int>
    )

    /**
     * Bentuk permintaan kirim ke server. Null bila data lokal tidak cocok dengan konten skenario
     * (skenario tidak dikenal, jumlah/indeks pilihan tidak valid): pengerjaan seperti itu tidak dikirim.
     */
    fun toRequest(uuid: String, attempt: SimAttempt, scenario: SimScenario?): SimulationAttemptRequest? {
        if (scenario == null || scenario.id != attempt.scenarioId) return null
        if (SimulationScoring.evaluate(scenario, attempt.choices) == null) return null
        return SimulationAttemptRequest(
            clientUuid = uuid.lowercase(),
            scenarioId = attempt.scenarioId,
            score = attempt.score,
            safe = attempt.safe,
            fair = attempt.fair,
            risky = attempt.risky,
            takenAtMs = attempt.timestamp,
            choices = attempt.choices
        )
    }

    /**
     * Mengubah data server menjadi bentuk lokal. Skor dan hitungan aman/cukup/berisiko DIHITUNG ULANG dari
     * choices (angka dari server tidak dipakai), supaya Riwayat, Detail, Rekap, Beranda, dan Profil konsisten.
     * Null (dilewati) bila skenario tidak dikenal, atau choices tidak valid untuk skenario itu.
     */
    fun toRestorable(dto: SimulationAttemptDto, scenariosById: Map<String, SimScenario>): Restorable? {
        if (dto.clientUuid.isBlank()) return null
        val scenario = scenariosById[dto.scenarioId] ?: return null
        val result = SimulationScoring.evaluate(scenario, dto.choices) ?: return null
        return Restorable(
            uuid = dto.clientUuid.lowercase(),
            scenarioId = dto.scenarioId,
            takenAtMs = dto.takenAtMs,
            score = result.score,
            safe = result.safe,
            fair = result.fair,
            risky = result.risky,
            choices = dto.choices
        )
    }

    /**
     * Memilih pengerjaan server yang harus ditambahkan ke perangkat. HANYA berdasarkan UUID:
     *  - UUID sudah dikenal perangkat ([knownUuids]) -> dilewati
     *  - UUID masih di antrean unggah ([pendingUuids]) -> dilewati
     *  - UUID yang muncul dua kali dalam daftar server -> diambil sekali
     * Skenario dan waktu yang sama TIDAK membuat dua pengerjaan dianggap sama. Hasil diurutkan dari yang terlama.
     */
    fun selectToRestore(
        server: List<Restorable>,
        knownUuids: Set<String>,
        pendingUuids: Set<String>
    ): List<Restorable> {
        val skip = HashSet<String>()
        knownUuids.mapTo(skip) { it.lowercase() }
        pendingUuids.mapTo(skip) { it.lowercase() }
        val out = ArrayList<Restorable>()
        for (a in server) {
            if (skip.add(a.uuid)) out.add(a)
        }
        return out.sortedWith(compareBy<Restorable> { it.takenAtMs }.thenBy { it.uuid })
    }

    // ---- Antrean unggah, disimpan sebagai teks "idLokal|uuid" ----

    fun encodePending(localId: Long, uuid: String): String = "$localId|${uuid.lowercase()}"

    /** idLokal -> uuid. Baris rusak diabaikan. */
    fun decodePending(entries: Collection<String>): Map<Long, String> {
        val map = LinkedHashMap<Long, String>()
        for (e in entries) {
            val p = e.split("|")
            if (p.size != 2) continue
            val id = p[0].toLongOrNull() ?: continue
            if (p[1].length != 36) continue
            map[id] = p[1].lowercase()
        }
        return map
    }
}
