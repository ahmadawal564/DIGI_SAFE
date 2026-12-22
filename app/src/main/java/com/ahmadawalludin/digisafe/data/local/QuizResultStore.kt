package com.ahmadawalludin.digisafe.data.local

import android.content.Context
import com.ahmadawalludin.digisafe.data.quiz.QuizRepository

data class QuizRecord(val bestScore: Int, val lastScore: Int, val attempts: Int)

/**
 * Menyimpan hasil kuis hanya di perangkat ini (SharedPreferences), terpisah per akun
 * yang sedang masuk. Yang disimpan: nilai terbaik, nilai terakhir, dan jumlah pengerjaan.
 * ZIP 12E: pengerjaan yang dipulihkan dari server ikut dihitung di sini (lihat applyRestoredFor) agar
 * Katalog, Profil, dan Riwayat tetap sejalan. Penulisan dikunci bersama QuizHistoryStore.
 */
class QuizResultStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val session = SessionManager(appContext)

    private fun owner(): String = session.email?.lowercase() ?: "tamu"
    private fun key(quizId: String, field: String) = keyFor(owner(), quizId, field)
    private fun keyFor(owner: String, quizId: String, field: String) = "q_" + owner + "_" + quizId + "_" + field

    private fun getFor(owner: String, quizId: String): QuizRecord? {
        val attempts = prefs.getInt(keyFor(owner, quizId, "attempts"), 0)
        if (attempts <= 0) return null
        return QuizRecord(
            bestScore = prefs.getInt(keyFor(owner, quizId, "best"), 0),
            lastScore = prefs.getInt(keyFor(owner, quizId, "last"), 0),
            attempts = attempts
        )
    }

    /** null = kuis ini belum pernah dikerjakan akun ini. */
    fun get(quizId: String): QuizRecord? {
        val attempts = prefs.getInt(key(quizId, "attempts"), 0)
        if (attempts <= 0) return null
        return QuizRecord(
            bestScore = prefs.getInt(key(quizId, "best"), 0),
            lastScore = prefs.getInt(key(quizId, "last"), 0),
            attempts = attempts
        )
    }

    /** Menyimpan hasil satu pengerjaan dan mengembalikan catatan terbaru. */
    fun record(quizId: String, score: Int): QuizRecord = synchronized(QuizHistoryStore.LOCK) {
        val previous = get(quizId)
        val updated = QuizRecord(
            bestScore = maxOf(previous?.bestScore ?: 0, score),
            lastScore = score,
            attempts = (previous?.attempts ?: 0) + 1
        )
        prefs.edit()
            .putInt(key(quizId, "best"), updated.bestScore)
            .putInt(key(quizId, "last"), updated.lastScore)
            .putInt(key(quizId, "attempts"), updated.attempts)
            .apply()
        updated
    }

    /**
     * ZIP 12E: menambahkan hasil pengerjaan yang dipulihkan dari server untuk akun tertentu.
     * Jumlah pengerjaan bertambah [addAttempts], nilai terbaik = yang tertinggi, nilai terakhir
     * = [lastScore] (bila diberikan). Data lokal yang sudah ada tidak pernah dikurangi.
     */
    fun applyRestoredFor(owner: String, quizId: String, addAttempts: Int, bestCandidate: Int, lastScore: Int?) {
        if (addAttempts <= 0) return
        synchronized(QuizHistoryStore.LOCK) {
            val o = owner.lowercase()
            val previous = getFor(o, quizId)
            prefs.edit()
                .putInt(keyFor(o, quizId, "best"), maxOf(previous?.bestScore ?: 0, bestCandidate))
                .putInt(keyFor(o, quizId, "last"), lastScore ?: previous?.lastScore ?: 0)
                .putInt(keyFor(o, quizId, "attempts"), (previous?.attempts ?: 0) + addAttempts)
                .apply()
        }
    }

    /** ZIP 12E: untuk pemeriksaan/uji; catatan akun tertentu. */
    fun recordOf(owner: String, quizId: String): QuizRecord? = getFor(owner.lowercase(), quizId)

    fun completedCount(): Int = QuizRepository.quizzes.count { get(it.id) != null }

    private companion object {
        const val FILE_NAME = "digisafe_quiz"
    }
}
