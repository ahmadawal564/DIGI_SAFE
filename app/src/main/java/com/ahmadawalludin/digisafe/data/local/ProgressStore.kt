package com.ahmadawalludin.digisafe.data.local

import android.content.Context
import com.ahmadawalludin.digisafe.data.learning.LearningRepository

/**
 * Menyimpan materi yang sudah ditandai selesai, hanya di perangkat ini.
 * Yang disimpan cuma ID materi (bukan data sensitif), dipisah per akun yang sedang masuk.
 * ZIP 12D: penyinkronan ke server dilakukan oleh ProgressSyncer; berkas ini tetap menjadi sumber
 * data untuk semua layar sehingga aplikasi tetap bekerja tanpa internet.
 */
class ProgressStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
    private val session = SessionManager(appContext)

    private fun key(): String = KEY_PREFIX + (session.email?.lowercase() ?: "tamu")

    fun completedIds(): Set<String> {
        val validIds = LearningRepository.materials.map { it.id }.toSet()
        val saved = prefs.getStringSet(key(), null) ?: return emptySet()
        return saved.filter { it in validIds }.toSet()
    }

    fun isCompleted(materialId: String): Boolean = materialId in completedIds()

    fun setCompleted(materialId: String, completed: Boolean) {
        // Salin ke himpunan baru: himpunan dari SharedPreferences tidak boleh diubah langsung
        synchronized(LOCK) {
            val updated = HashSet(prefs.getStringSet(key(), null) ?: emptySet())
            if (completed) updated.add(materialId) else updated.remove(materialId)
            prefs.edit().putStringSet(key(), updated).apply()
        }
    }

    /** ZIP 12D: progres milik akun tertentu (email huruf kecil), hanya ID materi yang dikenal. */
    fun completedIdsOf(email: String): Set<String> {
        val validIds = LearningRepository.materials.map { it.id }.toSet()
        val saved = prefs.getStringSet(KEY_PREFIX + email.lowercase(), null) ?: return emptySet()
        return saved.filter { it in validIds }.toSet()
    }

    /** ZIP 12D: dipakai ProgressSyncer setelah penggabungan. Hanya menulis untuk akun yang ditentukan. */
    fun replaceCompleted(email: String, ids: Set<String>) {
        prefs.edit().putStringSet(KEY_PREFIX + email.lowercase(), HashSet(ids)).apply()
    }

    fun completedCount(): Int = completedIds().size

    fun completedCountIn(categoryId: String): Int {
        val ids = completedIds()
        return LearningRepository.materialsOf(categoryId).count { it.id in ids }
    }

    companion object {
        /** Mengunci perubahan progres agar penggabungan server dan klik pengguna tidak saling menimpa. */
        val LOCK = Any()
        private const val FILE_NAME = "digisafe_learning"
        private const val KEY_PREFIX = "completed_"
    }
}
