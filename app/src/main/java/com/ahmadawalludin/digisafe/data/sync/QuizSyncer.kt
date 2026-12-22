package com.ahmadawalludin.digisafe.data.sync

import android.content.Context
import com.ahmadawalludin.digisafe.data.local.QuizHistoryStore
import com.ahmadawalludin.digisafe.data.local.QuizRecord
import com.ahmadawalludin.digisafe.data.local.QuizResultStore
import com.ahmadawalludin.digisafe.data.local.SessionManager
import com.ahmadawalludin.digisafe.data.quiz.QuizRepository
import com.ahmadawalludin.digisafe.data.remote.ApiError
import com.ahmadawalludin.digisafe.data.remote.ApiResult
import com.ahmadawalludin.digisafe.data.repository.AccountDataRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

/** Hasil menyimpan satu pengerjaan kuis di perangkat. */
data class QuizSaved(val previousBest: Int?, val record: QuizRecord)

/**
 * Menyinkronkan riwayat kuis dengan server (ZIP 12E).
 *
 *  - Penyimpanan lokal (QuizResultStore + QuizHistoryStore) tetap menjadi sumber untuk semua layar; kuis
 *    tetap bisa dikerjakan tanpa internet.
 *  - Setiap pengerjaan BARU mendapat satu clientUuid yang disimpan di antrean SEBELUM dikirim. Ulangan
 *    kiriman selalu memakai UUID yang sama, sehingga server tidak membuat data ganda (balasan 200).
 *  - Identitas pengerjaan = clientUuid. Kuis dan waktu yang sama TIDAK membuat dua pengerjaan dianggap sama.
 *  - Riwayat lama ZIP 01-11 tidak punya UUID dan tidak pernah masuk antrean: tidak diunggah, tidak dihapus.
 *  - Waktu HP tidak dimanipulasi. Jika server menolaknya (422), pengerjaan tetap ada di perangkat.
 *  - Server menentukan pemilik dari token; tidak ada user id yang dikirim.
 */
class QuizSyncer(
    context: Context,
    private val data: AccountDataRepository,
    private val newUuid: () -> String = { UUID.randomUUID().toString() }
) {
    private val appContext = context.applicationContext
    private val session = SessionManager(appContext)
    private val results = QuizResultStore(appContext)
    private val history = QuizHistoryStore(appContext)
    private val syncStore = QuizSyncStore(appContext)
    private val mutex = Mutex()

    /**
     * Dipanggil saat kuis selesai. Rekap, riwayat, dan pencatatan antrean dilakukan sekaligus di bawah
     * satu kunci. Pemanggil sebaiknya lalu memicu [sync] di latar belakang.
     */
    fun recordFinishedAttempt(
        quizId: String,
        score: Int,
        correct: Int,
        total: Int,
        answers: List<Int>,
        timestamp: Long = System.currentTimeMillis()
    ): QuizSaved = synchronized(QuizHistoryStore.LOCK) {
        val previousBest = results.get(quizId)?.bestScore
        val record = results.record(quizId, score)
        val attempt = history.add(quizId, timestamp, score, correct, total, answers)
        val email = session.email?.lowercase()
        if (session.isLoggedIn && email != null) {
            syncStore.enqueue(email, attempt.id, newUuid)
        }
        QuizSaved(previousBest, record)
    }

    suspend fun sync(): SyncOutcome = mutex.withLock { runSync() }

    private fun sameAccount(email: String): Boolean =
        session.isLoggedIn && session.email?.lowercase() == email

    private fun questionIdsByQuiz(): Map<String, List<String>> =
        QuizRepository.quizzes.associate { quiz -> quiz.id to quiz.questions.map { it.id } }

    private suspend fun runSync(): SyncOutcome {
        if (!session.isLoggedIn) return SyncOutcome.SKIPPED
        val email = session.email?.lowercase() ?: return SyncOutcome.SKIPPED
        val questionIds = questionIdsByQuiz()

        // 1) Kirim antrean (urut ID lokal). UUID sudah tersimpan di antrean, jadi ulangan memakai UUID yang sama.
        for ((localId, uuid) in syncStore.pending(email).toSortedMap()) {
            if (!sameAccount(email)) return SyncOutcome.SKIPPED
            val attempt = history.byIdFor(email, localId)
            val request = attempt?.let { a ->
                questionIds[a.quizId]?.let { ids -> QuizSyncLogic.toRequest(uuid, a, ids) }
            }
            if (request == null) {
                // Pengerjaan sudah tidak ada / tidak cocok dengan konten: buang dari antrean
                syncStore.removePending(email, localId)
                continue
            }
            when (val r = data.saveQuizAttempt(request)) {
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
        return when (val r = data.quizAttempts()) {
            is ApiResult.Failure -> outcomeOf(r.error)
            is ApiResult.Success -> {
                val server = r.data.mapNotNull { QuizSyncLogic.toRestorable(it, questionIds) }
                synchronized(QuizHistoryStore.LOCK) {
                    if (!sameAccount(email)) return SyncOutcome.SKIPPED
                    val toRestore = QuizSyncLogic.selectToRestore(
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

    /** Dipanggil di dalam kunci. Urutan: riwayat -> rekap -> tandai dikenal. */
    private fun applyRestored(email: String, list: List<QuizSyncLogic.Restorable>) {
        for (a in list) {
            history.addFor(email, a.quizId, a.takenAtMs, a.score, a.correct, a.total, a.answers)
        }
        val newest = history.allFor(email)
        for ((quizId, items) in list.groupBy { it.quizId }) {
            val newestScore = newest
                .filter { it.quizId == quizId }
                .maxWithOrNull(compareBy({ it.timestamp }, { it.id }))?.score
            results.applyRestoredFor(
                owner = email,
                quizId = quizId,
                addAttempts = items.size,
                bestCandidate = items.maxOf { it.score },
                lastScore = newestScore
            )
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
