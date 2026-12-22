package com.ahmadawalludin.digisafe.ui.home

/** Logika kecil Beranda tanpa Android, agar mudah diuji. */
object HomeLogic {

    /** Persentase 0..100 (dibulatkan ke bawah). Aman jika total 0. */
    fun percent(completed: Int, total: Int): Int {
        if (total <= 0) return 0
        return (completed.coerceIn(0, total) * 100) / total
    }

    /**
     * Nama sapaan dari nama tersimpan. Contoh: "ahmad awal" -> "Ahmad",
     * "awal.dev" -> "Awal". Mengembalikan "" jika kosong.
     */
    fun firstName(fullName: String?): String {
        val token = fullName.orEmpty()
            .trim()
            .split(' ', '.', '_', '-', '+')
            .firstOrNull { it.isNotEmpty() }
            ?: return ""
        return token.substring(0, 1).uppercase() + token.substring(1)
    }
}
