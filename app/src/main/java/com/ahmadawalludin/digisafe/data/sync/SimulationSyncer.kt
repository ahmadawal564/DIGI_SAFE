package com.ahmadawalludin.digisafe.data.sync

import android.content.Context
import com.ahmadawalludin.digisafe.data.local.SessionManager
import com.ahmadawalludin.digisafe.data.local.SimulationHistoryStore
import com.ahmadawalludin.digisafe.data.remote.ApiError
import com.ahmadawalludin.digisafe.data.remote.ApiResult
import com.ahmadawalludin.digisafe.data.repository.AccountDataRepository
import com.ahmadawalludin.digisafe.data.simulation.SimResult
import com.ahmadawalludin.digisafe.data.simulation.SimulationRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/**
 * Menyinkronkan riwayat simulasi dengan server (ZIP 12F), polanya sama dengan QuizSyncer (12E).
 *
 *  - SimulationHistoryStore tetap menjadi sumber untuk semua layar; simulasi tetap bisa dikerjakan tanpa internet.
 *  - Setiap simulasi BARU mendapat satu clientUuid yang disimpan di antrean SEBELUM dikirim. Ulangan kiriman
 *    selalu memakai UUID yang sama, sehingga server tidak membuat data ganda (balasan 200).
 *  - Identitas = clientUuid. Skenario dan waktu yang sama TIDAK membuat dua pengerjaan dianggap sama.
 *  - Riwayat lama ZIP 01-11 tidak punya UUID dan tidak pernah masuk antrean: tidak diunggah, tidak dihapus.
 *  - Waktu HP tidak dimanipulasi. Jika server menolaknya (422), pengerjaan tetap ada di perangkat.
 *  - Data dari server: skor/aman/cukup/berisiko dihitung ulang dari choices; yang tidak valid dilewati.
 *  - Server menentukan pemilik dari token; tidak ada user id yang dikirim.
 */
class SimulationSyncer(
    context: Context,
    private val data: AccountDataRepository,
    private val newUuid: () -> String = { UUID.randomUUID().toString() }
) {
    private val appContext = context.applicationContext
    private val session = SessionManager(appContext)
    private val history = SimulationHistoryStore(appContext)
    private val syncStore = SimulationSyncStore(appContext)
    private val mutex = Mutex()

    /**
     * Dipanggil saat simulasi selesai: menulis riwayat lokal dan mencatat antrean (dengan UUID) di bawah satu
     * kunci. Pemanggil sebaiknya lalu memicu [sync] di latar belakang.
     */
    fun recordFinishedAttempt(
        result: SimResult,
        timestamp: Long = System.currentTimeMillis()
    ) = synchronized(SimulationHistoryStore.LOCK) {
        val attempt = history.add(result, timestamp)
        val email = session.email?.lowercase()
        if (session.isLoggedIn && email != null) {
            syncStore.enqueue(email, attempt.id, newUuid)
        }
        attempt
    }

    suspend fun sync(): SyncOutcome = mutex.withLock { runSync() }

    private fun sameAccount(email: String): Boolean =
        session.isLoggedIn && session.email?.lowercase() == email

    private suspend fun runSync(): SyncOutcome {
        if (!session.isLoggedIn) return SyncOutcome.SKIPPED
        val email = session.email?.lowercase() ?: return SyncOutcome.SKIPPED
        val scenarios = SimulationRepository.scenarios.associateBy { it.id }

        // 1) Kirim antrean (urut ID lokal). UUID sudah tersimpan di antrean, jadi ulangan memakai UUID yang sama.
        for ((localId, uuid) in syncStore.pending(email).toSortedMap()) {
            if (!sameAccount(email)) return SyncOutcome.SKIPPED
            val attempt = history.byIdFor(email, localId)
            val request = attempt?.let { SimulationSyncLogic.toRequest(uuid, it, scenarios[it.scenarioId]) }
            if (request == null) {
                // Sudah tidak ada / tidak cocok dengan konten: buang dari antrean
                syncStore.removePending(email, localId)
                continue
            }
            when (val r = data.saveSimulationAttempt(request)) {
                is ApiResult.Success -> {
                    // 201 (baru) dan 200 (sudah tersimpan) sama-sama berarti server sudah punya UUID ini
                    syncStore.addKnown(email, uuid)
                    syncStore.removePending(email, localId)
                }
                is ApiResult.Failure -> when (ProgressMerge.classify(r.error)) {
                    // Ditolak permanen (mis. jam HP tidak valid, 422): tetap di perangkat, tidak macet
                    ProgressMerge.ErrorAction.DROP -> syncStore.removePending(email, localId)
                    else -> return outcomeOf(r.error)
                }
            }
        }

        // 2) Ambil riwayat server dan pulihkan yang belum dikenal (berdasarkan UUID saja)
        if (!sameAccount(email)) return SyncOutcome.SKIPPED
        return when (val r = data.simulationAttempts()) {
            is ApiResult.Failure -> outcomeOf(r.error)
            is ApiResult.Success -> {
                val server = r.data.mapNotNull { SimulationSyncLogic.toRestorable(it, scenarios) }
                synchronized(SimulationHistoryStore.LOCK) {
                    if (!sameAccount(email)) return SyncOutcome.SKIPPED
                    val toRestore = SimulationSyncLogic.selectToRestore(
                        server = server,
                        knownUuids = syncStore.known(email),
                        pendingUuids = syncStore.pending(email).values.toSet()
                    )
                    if (toRestore.isNotEmpty()) applyRestored(email, toRestore)
                }
                SyncOutcome.DONE
            }
        }
    }

    /** Dipanggil di dalam kunci. Urutan: riwayat dulu, baru tandai dikenal (lebih baik duplikat langka daripada hilang). */
    private fun applyRestored(email: String, list: List<SimulationSyncLogic.Restorable>) {
        for (a in list) {
            history.addFor(email, a.scenarioId, a.takenAtMs, a.score, a.safe, a.fair, a.risky, a.choices)
        }
        for (a in list) syncStore.addKnown(email, a.uuid)
    }

    private fun outcomeOf(error: ApiError): SyncOutcome =
        when (ProgressMerge.classify(error)) {
            ProgressMerge.ErrorAction.STOP_UNAUTHORIZED -> SyncOutcome.UNAUTHORIZED
            ProgressMerge.ErrorAction.STOP_OFFLINE -> SyncOutcome.OFFLINE
            else -> SyncOutcome.SERVER_PROBLEM
        }
}
