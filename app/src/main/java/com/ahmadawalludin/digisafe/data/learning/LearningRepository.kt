package com.ahmadawalludin.digisafe.data.learning

/**
 * Pintu tunggal untuk membaca materi. Saat ini membaca data lokal.
 * Pada tahap backend, isi fungsi-fungsi ini bisa diganti tanpa mengubah layar.
 */
object LearningRepository {

    val categories: List<LearningCategory> get() = LearningContent.categories
    val materials: List<LearningMaterial> get() = LearningContent.materials

    fun categoryById(id: String?): LearningCategory? =
        categories.firstOrNull { it.id == id }

    fun materialById(id: String?): LearningMaterial? =
        materials.firstOrNull { it.id == id }

    fun materialsOf(categoryId: String): List<LearningMaterial> =
        materials.filter { it.categoryId == categoryId }

    /**
     * Mencari materi. [categoryId] null = semua kategori. [query] dicocokkan
     * (tanpa membedakan huruf besar/kecil) dengan judul, ringkasan, dan nama kategori.
     */
    fun search(categoryId: String?, query: String): List<LearningMaterial> {
        val q = query.trim().lowercase()
        return materials.filter { material ->
            val inCategory = categoryId == null || material.categoryId == categoryId
            val matches = q.isEmpty() ||
                material.title.lowercase().contains(q) ||
                material.summary.lowercase().contains(q) ||
                (categoryById(material.categoryId)?.name?.lowercase()?.contains(q) == true)
            inCategory && matches
        }
    }
}
