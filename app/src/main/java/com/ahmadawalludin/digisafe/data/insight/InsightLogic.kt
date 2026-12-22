package com.ahmadawalludin.digisafe.data.insight

import com.ahmadawalludin.digisafe.data.quiz.QuizAttempt
import com.ahmadawalludin.digisafe.data.simulation.SimAttempt

/**
 * ZIP 11: logika ringkasan untuk Beranda dan Profil. Kotlin murni (tanpa Android) agar mudah diuji.
 * Semua hasil dihitung dari data yang benar-benar tersimpan; tidak ada angka contoh.
 */
enum class ActivityKind { QUIZ, SIMULATION }

/** Satu baris aktivitas terbaru. [refId] = id kuis atau id skenario. */
data class ActivityEntry(
    val kind: ActivityKind,
    val refId: String,
    val timestamp: Long,
    val score: Int
)

enum class LearnerLevel { PEMULA, MENENGAH, MAHIR, AHLI }

enum class BadgeKind { PEMULA, PEMBACA, PENJAWAB, TELITI, SIAGA, WASPADA }

data class BadgeStatus(val kind: BadgeKind, val unlocked: Boolean)

/** Selisih waktu yang ditampilkan ke pengguna. Teksnya disusun di layar (strings.xml). */
sealed interface RelativeTime {
    object JustNow : RelativeTime
    data class Minutes(val value: Int) : RelativeTime
    data class Hours(val value: Int) : RelativeTime
    object Yesterday : RelativeTime
    data class Days(val value: Int) : RelativeTime
}

object InsightLogic {

    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    /** Nilai minimum untuk badge "Teliti" dan "Waspada". */
    const val BADGE_SCORE = 80

    /** Aktivitas terbaru dari riwayat kuis dan simulasi, terbaru di atas, paling banyak [limit]. */
    fun recentActivity(
        quiz: List<QuizAttempt>,
        simulation: List<SimAttempt>,
        limit: Int
    ): List<ActivityEntry> {
        val all = quiz.map { ActivityEntry(ActivityKind.QUIZ, it.quizId, it.timestamp, it.score) } +
            simulation.map { ActivityEntry(ActivityKind.SIMULATION, it.scenarioId, it.timestamp, it.score) }
        return all.sortedByDescending { it.timestamp }.take(maxOf(0, limit))
    }

    /** Materi pertama (menurut urutan) yang belum selesai. null = semua sudah selesai atau daftar kosong. */
    fun nextMaterialId(orderedIds: List<String>, completed: Set<String>): String? =
        orderedIds.firstOrNull { it !in completed }

    /** Selisih waktu. Waktu di masa depan (jam perangkat diubah) dianggap "baru saja". */
    fun relativeTime(now: Long, then: Long): RelativeTime {
        val diff = now - then
        return when {
            diff < MINUTE -> RelativeTime.JustNow
            diff < HOUR -> RelativeTime.Minutes((diff / MINUTE).toInt())
            diff < DAY -> RelativeTime.Hours((diff / HOUR).toInt())
            diff < 2 * DAY -> RelativeTime.Yesterday
            else -> RelativeTime.Days((diff / DAY).toInt())
        }
    }

    /** Level dari persentase materi selesai: <30 Pemula, <60 Menengah, <100 Mahir, 100 Ahli. */
    fun level(completed: Int, total: Int): LearnerLevel {
        if (total <= 0) return LearnerLevel.PEMULA
        val done = completed.coerceIn(0, total)
        val percent = done * 100 / total
        return when {
            done == total -> LearnerLevel.AHLI
            percent >= 60 -> LearnerLevel.MAHIR
            percent >= 30 -> LearnerLevel.MENENGAH
            else -> LearnerLevel.PEMULA
        }
    }

    /**
     * Status enam badge. [bestQuizScore] / [bestSimScore] null = belum pernah dikerjakan.
     * [simulationsDone] = jumlah skenario berbeda yang pernah diselesaikan.
     */
    fun badges(
        materialsDone: Int,
        materialsTotal: Int,
        quizzesDone: Int,
        bestQuizScore: Int?,
        simulationsDone: Int,
        bestSimScore: Int?
    ): List<BadgeStatus> = listOf(
        BadgeStatus(BadgeKind.PEMULA, materialsDone >= 1),
        BadgeStatus(BadgeKind.PEMBACA, materialsTotal > 0 && materialsDone >= materialsTotal),
        BadgeStatus(BadgeKind.PENJAWAB, quizzesDone >= 1),
        BadgeStatus(BadgeKind.TELITI, (bestQuizScore ?: -1) >= BADGE_SCORE),
        BadgeStatus(BadgeKind.SIAGA, simulationsDone >= 1),
        BadgeStatus(BadgeKind.WASPADA, (bestSimScore ?: -1) >= BADGE_SCORE)
    )
}
