package com.ahmadawalludin.digisafe.data.sync

import com.ahmadawalludin.digisafe.data.remote.ApiError

/**
 * Aturan penggabungan progres materi antara perangkat dan server. Kotlin murni (tanpa Android)
 * agar bisa diuji unit.
 *
 * Istilah:
 *  - local      : materi selesai di perangkat (untuk akun yang sedang masuk)
 *  - server     : materi selesai menurut server (GET progress/materials)
 *  - lastSynced : keadaan server yang terakhir diketahui perangkat ini
 *  - pending    : perubahan pengguna yang belum terkirim (materi -> true = selesai, false = dibatalkan)
 */
object ProgressMerge {

    data class Result(
        val localAfter: Set<String>,
        val syncedAfter: Set<String>,
        /** Jumlah materi yang ditambahkan ke perangkat dari server. */
        val restored: Int,
        /** Jumlah materi yang dihapus dari perangkat karena dibatalkan di perangkat lain. */
        val removed: Int
    )

    /**
     * Aturan:
     *  1. Perubahan pengguna yang belum terkirim (pending) SELALU menang; keadaan lokalnya dipertahankan.
     *  2. Materi selesai di server tetapi belum ada di perangkat -> dipulihkan ke perangkat.
     *  3. Materi selesai di perangkat, tidak ada di server, dan DULU pernah ada di server (lastSynced)
     *     -> dibatalkan di perangkat lain, ikut dihapus dari perangkat.
     *  4. Materi selesai di perangkat, tidak ada di server, dan belum pernah disinkronkan
     *     (mis. progres lama dari ZIP 01-11) -> DIPERTAHANKAN. Tidak dihapus dan tidak diunggah otomatis.
     *  Hanya ID materi yang dikenal ([validIds]) yang dipakai.
     */
    fun merge(
        local: Set<String>,
        server: Set<String>,
        lastSynced: Set<String>,
        pending: Map<String, Boolean>,
        validIds: Set<String>
    ): Result {
        val serverValid = server.filterTo(HashSet()) { it in validIds }
        val localValid = local.filterTo(HashSet()) { it in validIds }
        val out = HashSet<String>()

        for (id in localValid) {
            when {
                id in pending -> out.add(id)                       // aturan 1
                id in serverValid -> out.add(id)
                id in lastSynced -> Unit                           // aturan 3: dibatalkan di tempat lain
                else -> out.add(id)                                // aturan 4: belum pernah disinkronkan
            }
        }
        for (id in serverValid) {
            if (id !in pending) out.add(id)                        // aturan 2
        }
        val restored = out.count { it !in localValid }
        val removed = localValid.count { it !in out }
        return Result(out, serverValid, restored, removed)
    }

    /** Apa yang harus dilakukan antrean saat satu pengiriman gagal. */
    enum class ErrorAction {
        /** Perubahan ditolak permanen (materi tidak dikenal / data tidak valid): buang dari antrean. */
        DROP,
        /** Tidak ada koneksi atau server lambat: berhenti, coba lagi nanti. */
        STOP_OFFLINE,
        /** Server bermasalah (5xx, 429, jawaban aneh): berhenti, coba lagi nanti. */
        STOP_SERVER,
        /** Token tidak sah / belum masuk: berhenti dan minta masuk ulang. */
        STOP_UNAUTHORIZED
    }

    fun classify(error: ApiError): ErrorAction = when {
        error is ApiError.NotLoggedIn || error.isUnauthorized -> ErrorAction.STOP_UNAUTHORIZED
        error is ApiError.NoConnection || error is ApiError.Timeout -> ErrorAction.STOP_OFFLINE
        error is ApiError.Server && (error.httpCode == 404 || error.httpCode == 400 || error.httpCode == 422) -> ErrorAction.DROP
        else -> ErrorAction.STOP_SERVER
    }

    // ---- Penyimpanan antrean sebagai teks "idMateri:1" / "idMateri:0" ----

    fun encodePending(materialId: String, completed: Boolean): String = "$materialId:${if (completed) 1 else 0}"

    fun decodePending(entries: Collection<String>): Map<String, Boolean> {
        val map = HashMap<String, Boolean>()
        for (e in entries) {
            val i = e.lastIndexOf(':')
            if (i <= 0 || i != e.length - 2) continue
            when (e[i + 1]) {
                '1' -> map[e.substring(0, i)] = true
                '0' -> map[e.substring(0, i)] = false
            }
        }
        return map
    }
}
