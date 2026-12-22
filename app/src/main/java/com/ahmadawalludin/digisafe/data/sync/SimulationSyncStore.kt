package com.ahmadawalludin.digisafe.data.sync

import android.content.Context

/**
 * Catatan sinkronisasi riwayat simulasi, dipisah per akun (kunci = email huruf kecil):
 *  - antrean unggah: pengerjaan lokal (ID lokal) yang belum terkonfirmasi server, beserta UUID-nya
 *  - UUID yang sudah dikenal perangkat (sudah terkirim dari sini, atau sudah dipulihkan dari server)
 * Hanya berisi ID dan UUID. Tidak ada token, kata sandi, user id, maupun isi jawaban.
 */
class SimulationSyncStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun pending(email: String): Map<Long, String> =
        SimulationSyncLogic.decodePending(prefs.getStringSet(PENDING + email, null) ?: emptySet())

    /**
     * Mendaftarkan pengerjaan ke antrean dan mengembalikan UUID-nya. Jika pengerjaan itu SUDAH ada di
     * antrean, UUID lama dikembalikan (tidak dibuat baru) sehingga ulangan kiriman selalu memakai UUID yang sama.
     */
    @Synchronized
    fun enqueue(email: String, localId: Long, newUuid: () -> String): String {
        val current = LinkedHashMap(pending(email))
        current[localId]?.let { return it }
        val uuid = newUuid().lowercase()
        current[localId] = uuid
        savePending(email, current)
        return uuid
    }

    @Synchronized
    fun removePending(email: String, localId: Long) {
        val current = LinkedHashMap(pending(email))
        if (current.remove(localId) != null) savePending(email, current)
    }

    @Synchronized
    fun known(email: String): Set<String> = HashSet(prefs.getStringSet(KNOWN + email, null) ?: emptySet())

    @Synchronized
    fun addKnown(email: String, uuid: String) {
        val set = known(email).toMutableSet()
        if (set.add(uuid.lowercase())) prefs.edit().putStringSet(KNOWN + email, HashSet(set)).apply()
    }

    private fun savePending(email: String, map: Map<Long, String>) {
        val set = HashSet<String>()
        for ((id, uuid) in map) set.add(SimulationSyncLogic.encodePending(id, uuid))
        prefs.edit().putStringSet(PENDING + email, set).apply()
    }

    private companion object {
        const val FILE_NAME = "digisafe_sim_sync"
        const val PENDING = "pending_"
        const val KNOWN = "known_"
    }
}
