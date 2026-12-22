package com.ahmadawalludin.digisafe.data.sync

import com.ahmadawalludin.digisafe.data.quiz.QuizAttempt
import com.ahmadawalludin.digisafe.data.remote.QuizAnswerDto
import com.ahmadawalludin.digisafe.data.remote.QuizAttemptDto
import com.ahmadawalludin.digisafe.data.remote.QuizAttemptRequest

/**
 * Aturan sinkronisasi riwayat kuis (ZIP 12E). Kotlin murni (tanpa Android) agar bisa diuji unit.
 *
 * IDENTITAS pengerjaan = clientUuid, BUKAN kombinasi kuis + waktu. Dua pengerjaan berbeda yang kebetulan
 * memiliki kuis dan waktu yang sama tidak pernah dianggap sama.
 */
object QuizSyncLogic {

    /** Pengerjaan dari server yang sudah dikonversi ke bentuk lokal. [uuid] selalu huruf kecil. */
    data class Restorable(
        val uuid: String,
        val quizId: String,
        val takenAtMs: Long,
        val score: Int,
        val correct: Int,
        val total: Int,
        /** Indeks pilihan per soal, -1 = tidak dijawab (bentuk yang dipakai aplikasi). */
        val answers: List<Int>
    )

    /**
     * Bentuk permintaan kirim ke server. Mengembalikan null bila data lokal tidak cocok dengan konten
     * kuis (mis. jumlah jawaban berbeda): pengerjaan seperti itu tidak dikirim.
     * [questionIds] = ID soal kuis itu, berurutan. -1 menjadi selectedIndex = null.
     */
    fun toRequest(uuid: String, attempt: QuizAttempt, questionIds: List<String>): QuizAttemptRequest? {
        if (questionIds.isEmpty() || attempt.answers.size != questionIds.size) return null
        if (attempt.total != questionIds.size) return null
        val answers = attempt.answers.mapIndexed { pos, selected ->
            QuizAnswerDto(questionId = questionIds[pos], selectedIndex = if (selected < 0) null else selected)
        }
        return QuizAttemptRequest(
            clientUuid = uuid.lowercase(),
            quizId = attempt.quizId,
            score = attempt.score,
            correct = attempt.correct,
            total = attempt.total,
            takenAtMs = attempt.timestamp,
            answers = answers
        )
    }

    /**
     * Mengubah data server menjadi bentuk lokal. Null (dilewati) bila kuis tidak dikenal, urutan/ID soal
     * tidak cocok dengan konten aplikasi, atau indeks jawaban di luar 0..3. [questionIdsByQuiz] = konten
     * aplikasi: ID kuis -> ID soal berurutan.
     */
    fun toRestorable(dto: QuizAttemptDto, questionIdsByQuiz: Map<String, List<String>>): Restorable? {
        val ids = questionIdsByQuiz[dto.quizId] ?: return null
        if (dto.clientUuid.isBlank() || dto.answers.size != ids.size || dto.total != ids.size) return null
        val answers = ArrayList<Int>(ids.size)
        for ((pos, a) in dto.answers.withIndex()) {
            if (a.questionId != ids[pos]) return null
            val sel = a.selectedIndex
            if (sel != null && sel !in 0..3) return null
            answers.add(sel ?: -1)
        }
        return Restorable(dto.clientUuid.lowercase(), dto.quizId, dto.takenAtMs, dto.score, dto.correct, dto.total, answers)
    }

    /**
     * Memilih pengerjaan server yang harus ditambahkan ke perangkat. HANYA berdasarkan UUID:
     *  - UUID sudah dikenal perangkat ([knownUuids]: sudah terkirim dari sini atau sudah dipulihkan) -> dilewati
     *  - UUID masih di antrean unggah ([pendingUuids]: server sudah menerima tetapi balasan belum sampai) -> dilewati
     *  - UUID yang muncul dua kali dalam daftar server -> diambil sekali
     * Kuis dan waktu yang sama TIDAK membuat dua pengerjaan dianggap sama. Hasil diurutkan dari yang terlama.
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
