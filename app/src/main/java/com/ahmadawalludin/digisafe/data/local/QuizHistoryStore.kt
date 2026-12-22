package com.ahmadawalludin.digisafe.data.local

import android.content.Context
import com.ahmadawalludin.digisafe.data.quiz.QuizAttempt
import com.ahmadawalludin.digisafe.data.quiz.QuizHistoryCodec

/**
 * Menyimpan SETIAP pengerjaan kuis sebagai riwayat baru (tidak menimpa yang lama),
 * di perangkat ini dan terpisah per akun yang sedang masuk.
 * Batas 500 pengerjaan per akun; yang paling lama dibuang bila lewat.
 * ZIP 12E: penyinkronan ke server dilakukan oleh QuizSyncer; berkas ini tetap menjadi sumber data layar.
 * Penulisan dikunci ([LOCK]) agar klik pengguna dan pemulihan dari server tidak saling menimpa.
 */
class QuizHistoryStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val session = SessionManager(appContext)

    private fun currentOwner(): String = session.email?.lowercase() ?: "tamu"
    private fun keyFor(owner: String): String = "history_$owner"

    private fun load(owner: String): List<QuizAttempt> =
        QuizHistoryCodec.decodeAll(prefs.getString(keyFor(owner), null))

    /** Semua riwayat akun ini, urutan penyimpanan. Urutkan sendiri bila perlu. */
    fun all(): List<QuizAttempt> = load(currentOwner())

    fun byId(id: Long): QuizAttempt? = load(currentOwner()).firstOrNull { it.id == id }

    /** ZIP 12E: untuk akun tertentu (email huruf kecil). */
    fun allFor(email: String): List<QuizAttempt> = load(email.lowercase())

    fun byIdFor(email: String, id: Long): QuizAttempt? = load(email.lowercase()).firstOrNull { it.id == id }

    fun add(
        quizId: String,
        timestamp: Long,
        score: Int,
        correct: Int,
        total: Int,
        answers: List<Int>
    ): QuizAttempt = addFor(currentOwner(), quizId, timestamp, score, correct, total, answers)

    /** ZIP 12E: menambah pengerjaan untuk akun tertentu. Selalu menambah baris baru dengan ID lokal unik. */
    fun addFor(
        owner: String,
        quizId: String,
        timestamp: Long,
        score: Int,
        correct: Int,
        total: Int,
        answers: List<Int>
    ): QuizAttempt = synchronized(LOCK) {
        val existing = load(owner)
        // ID selalu unik dan naik, walau dua pengerjaan terjadi di milidetik yang sama
        val id = maxOf(timestamp, (existing.maxOfOrNull { it.id } ?: 0L) + 1L)
        val attempt = QuizAttempt(id, quizId, timestamp, score, correct, total, answers)
        val updated = (existing + attempt).sortedBy { it.id }.takeLast(MAX_ENTRIES)
        prefs.edit().putString(keyFor(owner), QuizHistoryCodec.encodeAll(updated)).apply()
        attempt
    }

    companion object {
        /** Mengunci perubahan riwayat dan rekap kuis (dipakai bersama oleh QuizResultStore dan QuizSyncer). */
        val LOCK = Any()
        private const val FILE_NAME = "digisafe_quiz_history"
        private const val MAX_ENTRIES = 500
    }
}
