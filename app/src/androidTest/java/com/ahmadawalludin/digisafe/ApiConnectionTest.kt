package com.ahmadawalludin.digisafe

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ahmadawalludin.digisafe.data.remote.ApiConfig
import com.ahmadawalludin.digisafe.data.remote.ApiProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * ZIP 12B - TES KONEKSI dari Android ke DIGI SAFE API (hanya MEMBACA, tidak membuat/mengubah data).
 *
 * Syarat: XAMPP (Apache dan MySQL) menyala, folder digi_safe_api sudah terpasang (ZIP 12A),
 * dan tes dijalankan di EMULATOR (BASE_URL memakai 10.0.2.2).
 * Cara menjalankan: klik kanan berkas ini di Android Studio > Run 'ApiConnectionTest'.
 * Tes ini tidak menyentuh token login, data lokal, maupun data akun mana pun.
 */
@RunWith(AndroidJUnit4::class)
class ApiConnectionTest {

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun baseUrl_isConfiguredForEmulator() {
        assertTrue(ApiConfig.BASE_URL.endsWith("/v1/"))
        assertFalse("Emulator tidak boleh memakai localhost", ApiConfig.BASE_URL.contains("localhost"))
    }

    @Test
    fun apiHealth_isReachable() = runBlocking {
        val result = ApiProvider.get(context).health.checkApi()
        val data = result.getOrNull()
        assertNotNull("API tidak terjangkau: ${result.errorOrNull()?.userMessage()}", data)
        assertEquals("digi-safe-api", data!!.service)
        assertEquals("v1", data.version)
    }

    @Test
    fun database_isReachableThroughApi() = runBlocking {
        val result = ApiProvider.get(context).health.checkDatabase()
        assertNotNull("Database tidak terjangkau: ${result.errorOrNull()?.userMessage()}", result.getOrNull())
    }
}
