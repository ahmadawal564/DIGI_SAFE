package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.remote.ApiConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ApiConfigTest {

    @Test
    fun baseUrl_endsWithSlash_andIsNotLocalhost() {
        assertTrue(ApiConfig.BASE_URL.endsWith("/"))
        assertTrue(ApiConfig.BASE_URL.endsWith("/v1/"))
        // Emulator tidak boleh memakai localhost
        assertFalse(ApiConfig.BASE_URL.contains("localhost"))
        assertEquals("http://10.0.2.2/digi_safe_api/v1/", ApiConfig.EMULATOR_BASE_URL)
    }

    @Test
    fun normalize_addsTrailingSlashOnce() {
        assertEquals("http://10.0.2.2/digi_safe_api/v1/", ApiConfig.normalizeBaseUrl("http://10.0.2.2/digi_safe_api/v1"))
        assertEquals("http://10.0.2.2/digi_safe_api/v1/", ApiConfig.normalizeBaseUrl("  http://10.0.2.2/digi_safe_api/v1/ "))
        assertEquals("https://contoh.id/api/v1/", ApiConfig.normalizeBaseUrl("https://contoh.id/api/v1"))
    }

    @Test
    fun normalize_rejectsUrlWithoutScheme() {
        try {
            ApiConfig.normalizeBaseUrl("10.0.2.2/digi_safe_api/v1/")
            fail("Seharusnya ditolak")
        } catch (e: IllegalArgumentException) {
            // benar
        }
    }
}
