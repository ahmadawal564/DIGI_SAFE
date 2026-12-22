package com.ahmadawalludin.digisafe.data.learning

import androidx.annotation.DrawableRes

/** Satu kategori materi (mis. Phishing). */
data class LearningCategory(
    val id: String,
    val name: String,
    val description: String,
    @DrawableRes val iconRes: Int
)

/** Satu materi pembelajaran lengkap. Tidak berisi data pengguna. */
data class LearningMaterial(
    val id: String,
    val categoryId: String,
    val title: String,
    val summary: String,
    val readMinutes: Int,
    /** Penjelasan, satu elemen = satu paragraf. */
    val body: List<String>,
    val example: String,
    val tips: List<String>,
    val recap: String
)
