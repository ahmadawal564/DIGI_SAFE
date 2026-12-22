package com.ahmadawalludin.digisafe.ui.learn

import androidx.lifecycle.ViewModel

/**
 * Menyimpan pilihan kategori dan kata kunci pencarian di katalog Belajar.
 * Dipakai bersama oleh Beranda (untuk membuka kategori tertentu) dan halaman Belajar.
 * Dibuat per Activity agar tetap ada saat layar diputar.
 */
class LearnViewModel : ViewModel() {

    var selectedCategoryId: String? = null
    var query: String = ""

    /** Dipanggil sebelum berpindah ke menu Belajar. null = tampilkan semua kategori. */
    fun showCategory(categoryId: String?) {
        selectedCategoryId = categoryId
        query = ""
    }
}
