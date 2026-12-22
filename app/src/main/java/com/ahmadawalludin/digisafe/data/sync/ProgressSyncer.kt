package com.ahmadawalludin.digisafe.data.sync

import android.content.Context
import com.ahmadawalludin.digisafe.data.learning.LearningRepository
import com.ahmadawalludin.digisafe.data.local.ProgressStore
import com.ahmadawalludin.digisafe.data.local.SessionManager
import com.ahmadawalludin.digisafe.data.remote.ApiResult
import com.ahmadawalludin.digisafe.data.repository.AccountDataRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Hasil satu putaran sinkronisasi. */
enum class SyncOutcome {
    /** Perubahan terkirim dan progres server sudah digabung. */
    DONE,
    /** Tidak ada koneksi / server lambat. Perubahan tetap aman di antrean. */
    OFFLINE,
    /** Server bermasalah (5xx, 429, jawaban tidak dikenal). Perubahan tetap aman di antrean. */
    SERVER_PROBLEM,
    /** Token tidak sah: pengguna harus masuk lagi. */
    UNAUTHORIZED,
    /** Tidak dijalankan (belum masuk lewat server, atau akun berganti di tengah proses). */
    SKIPPED
}

/**
 * Menyinkronkan progres materi dengan server (ZIP 12D).
 *
 * Prinsip:
 *  - ProgressStore (lokal) tetap satu-satunya sumber untuk layar; aplikasi tetap bekerja tanpa internet.
 *  - Perubahan pengguna dicatat di antrean (ProgressSyncStore) lalu dikirim per materi
 *    (PUT progress/materials/{id}). Server menentukan pemilik dari token; tidak ada user id yang dikirim.
 *  - Setelah antrean terkirim, daftar progres server (GET) digabung memakai [ProgressMerge].
 *  - Progres lokal tidak pernah dihapus kecuali materi itu memang dibatalkan di perangkat lain
 *    (pernah tersinkron, lalu hilang dari server). Progres lama ZIP 01-11 tidak diunggah otomatis.
 */
class ProgressSyncer(
    context: Context,
    private val data: AccountDataRepository
) {
    private val appContext = context.applicationContext
    private val session = SessionManager(appContext)
    private val store = ProgressStore(appContext)
    private val syncStore = ProgressSyncStore(appContext)
    private val mutex = Mutex()

    /**
     * Dipanggil saat pengguna menandai / membatalkan materi. Perubahan lokal dan pencatatan antrean
     * dilakukan sekaligus (tidak bisa disela proses penggabungan).
     * Pemanggil sebaiknya lalu memicu [sync] di latar belakang.
     */
    fun recordUserChange(materialId: String, completed: Boolean) {
        synchronized(ProgressStore.LOCK) {
            store.setCompleted(materialId, completed)
            val email = session.email?.lowercase()
            if (session.isLoggedIn && email != null) {
                syncStore.enqueue(email, materialId, completed)
            }
        }
    }

    suspend fun sync(): SyncOutcome = mutex.withLock { runSync() }

    private fun sameAccount(email: String): Boolean =
        session.isLoggedIn && session.email?.lowercase() == email

    private suspend fun runSync(): SyncOutcome {
        if (!session.isLoggedIn) return SyncOutcome.SKIPPED
        val email = session.email?.lowercase() ?: return SyncOutcome.SKIPPED

        // 1) Kirim antrean (urut agar hasilnya konsisten)
        val synced = HashSet(syncStore.synced(email))
        for ((id, done) in syncStore.pending(email).toSortedMap()) {
            if (!sameAccount(email)) return SyncOutcome.SKIPPED
            when (val r = data.setMaterialCompleted(id, done)) {
                is ApiResult.Success -> {
                    syncStore.removePendingIfSame(email, id, done)
                    if (done) synced.add(id) else synced.remove(id)
                }
                is ApiResult.Failure -> when (ProgressMerge.classify(r.error)) {
                    ProgressMerge.ErrorAction.DROP -> syncStore.removePendingIfSame(email, id, done)
                    else -> {
                        syncStore.setSynced(email, synced)
                        return outcomeOf(r.error)
                    }
                }
            }
        }
        syncStore.setSynced(email, synced)

        // 2) Ambil progres server lalu gabungkan
        if (!sameAccount(email)) return SyncOutcome.SKIPPED
        return when (val r = data.completedMaterials()) {
            is ApiResult.Failure -> outcomeOf(r.error)
            is ApiResult.Success -> {
                synchronized(ProgressStore.LOCK) {
                    if (!sameAccount(email)) return SyncOutcome.SKIPPED
                    val result = ProgressMerge.merge(
                        local = store.completedIdsOf(email),
                        server = r.data.toSet(),
                        lastSynced = syncStore.synced(email),
                        pending = syncStore.pending(email),
                        validIds = LearningRepository.materials.map { it.id }.toSet()
                    )
                    store.replaceCompleted(email, result.localAfter)
                    syncStore.setSynced(email, result.syncedAfter)
                }
                SyncOutcome.DONE
            }
        }
    }

    private fun outcomeOf(error: com.ahmadawalludin.digisafe.data.remote.ApiError): SyncOutcome =
        when (ProgressMerge.classify(error)) {
            ProgressMerge.ErrorAction.STOP_UNAUTHORIZED -> SyncOutcome.UNAUTHORIZED
            ProgressMerge.ErrorAction.STOP_OFFLINE -> SyncOutcome.OFFLINE
            else -> SyncOutcome.SERVER_PROBLEM
        }
}
