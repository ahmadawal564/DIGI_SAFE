package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.learning.LearningRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningRepositoryTest {

    @Test
    fun limaKategoriDenganMinimalTigaMateri() {
        assertEquals(5, LearningRepository.categories.size)
        for (category in LearningRepository.categories) {
            assertTrue(category.name, LearningRepository.materialsOf(category.id).size >= 3)
        }
    }

    @Test
    fun idMateriUnikDanKategoriValid() {
        val ids = LearningRepository.materials.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        for (m in LearningRepository.materials) {
            assertNotNull(m.id, LearningRepository.categoryById(m.categoryId))
        }
    }

    @Test
    fun isiMateriLayak() {
        for (m in LearningRepository.materials) {
            assertTrue(m.id, m.title.isNotBlank() && m.summary.isNotBlank())
            assertTrue(m.id, m.readMinutes in 1..15)
            assertTrue(m.id, m.body.size >= 2 && m.body.all { it.length > 40 })
            assertTrue(m.id, m.example.length > 40)
            assertTrue(m.id, m.tips.size >= 3 && m.tips.all { it.isNotBlank() })
            assertTrue(m.id, m.recap.length > 20)
        }
    }

    @Test
    fun pencarian() {
        assertEquals(15, LearningRepository.search(null, "").size)
        assertEquals(3, LearningRepository.search("password", "  ").size)
        assertTrue(LearningRepository.search(null, "PHISHING").size >= 3)
        assertTrue(LearningRepository.search(null, "verifikasi dua").any { it.id == "akun_1" })
        assertTrue(LearningRepository.search("phishing", "otp").isEmpty() ||
            LearningRepository.search("phishing", "otp").all { it.categoryId == "phishing" })
        assertTrue(LearningRepository.search(null, "zzzzqq").isEmpty())
    }

    @Test
    fun cariById() {
        assertNotNull(LearningRepository.materialById("phishing_2"))
        assertNull(LearningRepository.materialById("tidak_ada"))
        assertNull(LearningRepository.materialById(null))
    }
}
