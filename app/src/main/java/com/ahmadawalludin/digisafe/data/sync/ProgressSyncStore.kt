package com.ahmadawalludin.digisafe.data.sync

import android.content.Context

/**
 * Catatan sinkronisasi progres materi, dipisah per akun (kunci = email huruf kecil).
 * Isinya hanya ID materi (bukan data sensitif):
 *  - antrean perubahan yang belum terkirim ke server (pending)
 *  - keadaan server yang terakhir diketahui (synced)
 * Tidak menyimpan token, kata sandi, maupun user id. Data progres itu sendiri tetap di ProgressStore.
 */
class ProgressSyncStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun pending(email: String): Map<String, Boolean> =
        ProgressMerge.decodePending(prefs.getStringSet(PENDING + email, null) ?: emptySet())

    /** Perubahan terbaru untuk satu materi menggantikan perubahan lama materi itu. */
    @Synchronized
    fun enqueue(email: String, materialId: String, completed: Boolean) {
        val current = HashMap(pending(email))
        current[materialId] = completed
        savePending(email, current)
    }

    /** Menghapus dari antrean HANYA jika isinya masih sama (pengguna belum mengubahnya lagi). */
    @Synchronized
    fun removePendingIfSame(email: String, materialId: String, completed: Boolean) {
        val current = HashMap(pending(email))
        if (current[materialId] == completed) {
            current.remove(materialId)
            savePending(email, current)
        }
    }

    @Synchronized
    fun synced(email: String): Set<String> = HashSet(prefs.getStringSet(SYNCED + email, null) ?: emptySet())

    @Synchronized
    fun setSynced(email: String, ids: Set<String>) {
        prefs.edit().putStringSet(SYNCED + email, HashSet(ids)).apply()
    }

    private fun savePending(email: String, map: Map<String, Boolean>) {
        val set = HashSet<String>()
        for ((id, done) in map) set.add(ProgressMerge.encodePending(id, done))
        prefs.edit().putStringSet(PENDING + email, set).apply()
    }

    private companion object {
        const val FILE_NAME = "digisafe_progress_sync"
        const val PENDING = "pending_"
        const val SYNCED = "synced_"
    }
}
