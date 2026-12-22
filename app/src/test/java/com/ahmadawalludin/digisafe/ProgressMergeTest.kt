package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.remote.ApiError
import com.ahmadawalludin.digisafe.data.sync.ProgressMerge
import com.ahmadawalludin.digisafe.data.sync.ProgressMerge.ErrorAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Menguji aturan penggabungan progres materi dan klasifikasi kesalahan sinkronisasi. */
class ProgressMergeTest {

    private val valid = setOf("phishing_1", "phishing_2", "akun_1", "akun_2", "data_1")

    private fun merge(
        local: Set<String> = emptySet(),
        server: Set<String> = emptySet(),
        synced: Set<String> = emptySet(),
        pending: Map<String, Boolean> = emptyMap()
    ) = ProgressMerge.merge(local, server, synced, pending, valid)

    @Test
    fun freshDevice_restoresServerProgress() {
        val r = merge(server = setOf("phishing_1", "akun_1"))
        assertEquals(setOf("phishing_1", "akun_1"), r.localAfter)
        assertEquals(2, r.restored)
        assertEquals(0, r.removed)
        assertEquals(setOf("phishing_1", "akun_1"), r.syncedAfter)
    }

    @Test
    fun legacyLocalProgress_isKept_notUploaded_notDeleted() {
        // Progres lama (ZIP 01-11): ada di perangkat, belum pernah tersinkron, tidak ada di server.
        val r = merge(local = setOf("phishing_1"), server = emptySet(), synced = emptySet())
        assertEquals(setOf("phishing_1"), r.localAfter)
        assertEquals(emptySet<String>(), r.syncedAfter) // tidak dianggap ada di server
        assertEquals(0, r.removed)
    }

    @Test
    fun localAndServer_areUnioned_withoutLoss() {
        val r = merge(local = setOf("phishing_1", "akun_1"), server = setOf("akun_1", "data_1"), synced = setOf("akun_1"))
        assertEquals(setOf("phishing_1", "akun_1", "data_1"), r.localAfter)
    }

    @Test
    fun removedOnAnotherDevice_isRemovedHere() {
        // akun_1 pernah tersinkron, kini hilang dari server -> dibatalkan di perangkat lain
        val r = merge(local = setOf("akun_1", "phishing_1"), server = setOf("phishing_1"), synced = setOf("akun_1", "phishing_1"))
        assertEquals(setOf("phishing_1"), r.localAfter)
        assertEquals(1, r.removed)
    }

    @Test
    fun pendingUnmark_winsOverServer() {
        // Pengguna membatalkan phishing_1 saat offline; server masih menyimpannya.
        val r = merge(local = emptySet(), server = setOf("phishing_1"), synced = setOf("phishing_1"), pending = mapOf("phishing_1" to false))
        assertTrue("phishing_1" !in r.localAfter)
    }

    @Test
    fun pendingMark_isKept_evenIfServerLacksIt() {
        val r = merge(local = setOf("akun_2"), server = emptySet(), synced = setOf("akun_2"), pending = mapOf("akun_2" to true))
        assertEquals(setOf("akun_2"), r.localAfter)
    }

    @Test
    fun unknownIds_areIgnored() {
        val r = merge(local = setOf("hantu_9"), server = setOf("hantu_8", "akun_1"))
        assertEquals(setOf("akun_1"), r.localAfter)
        assertEquals(setOf("akun_1"), r.syncedAfter)
    }

    @Test
    fun mergeIsIdempotent() {
        val first = merge(local = setOf("phishing_1"), server = setOf("akun_1"), synced = emptySet())
        val second = ProgressMerge.merge(first.localAfter, setOf("akun_1"), first.syncedAfter, emptyMap(), valid)
        assertEquals(first.localAfter, second.localAfter)
        assertEquals(0, second.restored)
        assertEquals(0, second.removed)
    }

    @Test
    fun pendingCodec_roundTrip_andIgnoresBrokenEntries() {
        val encoded = listOf(ProgressMerge.encodePending("phishing_1", true), ProgressMerge.encodePending("akun_2", false))
        assertEquals(mapOf("phishing_1" to true, "akun_2" to false), ProgressMerge.decodePending(encoded))
        val broken = listOf("tanpa_titik_dua", ":1", "x:2", "x:", "y:10", "ok_1:1")
        assertEquals(mapOf("ok_1" to true), ProgressMerge.decodePending(broken))
    }

    @Test
    fun errorClassification() {
        assertEquals(ErrorAction.STOP_UNAUTHORIZED, ProgressMerge.classify(ApiError.NotLoggedIn))
        assertEquals(ErrorAction.STOP_UNAUTHORIZED, ProgressMerge.classify(ApiError.Server(401, "", emptyMap())))
        assertEquals(ErrorAction.STOP_OFFLINE, ProgressMerge.classify(ApiError.NoConnection))
        assertEquals(ErrorAction.STOP_OFFLINE, ProgressMerge.classify(ApiError.Timeout))
        assertEquals(ErrorAction.DROP, ProgressMerge.classify(ApiError.Server(404, "Materi tidak dikenal", emptyMap())))
        assertEquals(ErrorAction.DROP, ProgressMerge.classify(ApiError.Server(422, "Data tidak valid", emptyMap())))
        assertEquals(ErrorAction.STOP_SERVER, ProgressMerge.classify(ApiError.Server(500, "", emptyMap())))
        assertEquals(ErrorAction.STOP_SERVER, ProgressMerge.classify(ApiError.Server(429, "", emptyMap())))
        assertEquals(ErrorAction.STOP_SERVER, ProgressMerge.classify(ApiError.Malformed))
    }
}
