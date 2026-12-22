package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.auth.AuthField
import com.ahmadawalludin.digisafe.data.auth.AuthFormMapper
import com.ahmadawalludin.digisafe.data.remote.ApiError
import com.ahmadawalludin.digisafe.data.remote.ApiResponseMapper
import com.ahmadawalludin.digisafe.data.remote.ApiResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Menguji pemetaan kesalahan server -> pesan layar Masuk/Daftar, memakai JSON ASLI dari server
 * (src/test/resources/api). Jalurnya sama dengan di aplikasi: ApiResponseMapper.fromHttp -> AuthFormMapper.
 */
class AuthFormMapperTest {

    private fun fixture(name: String): String =
        javaClass.classLoader!!.getResourceAsStream("api/$name")!!.bufferedReader(Charsets.UTF_8).use { it.readText() }

    private fun errorOf(code: Int, name: String): ApiError {
        val r = ApiResponseMapper.fromHttp<Any>(code, null, fixture(name))
        return (r as ApiResult.Failure).error
    }

    @Test
    fun login401_showsServerMessageOnPasswordField() {
        val f = AuthFormMapper.forLogin(errorOf(401, "login_bad.401.json"))
        assertEquals("Email atau kata sandi salah", f.message)
        assertEquals("Email atau kata sandi salah", f.fieldMessages[AuthField.PASSWORD])
        assertNull(f.retryAfterSeconds)
    }

    @Test
    fun login401_withoutServerMessage_usesLoginText_notSessionExpiredText() {
        val f = AuthFormMapper.forLogin(ApiError.Server(401, "", emptyMap()))
        assertEquals(AuthFormMapper.DEFAULT_LOGIN_FAILED, f.message)
    }

    @Test
    fun login429_showsExactWaitFromRetryAfterSeconds() {
        val f = AuthFormMapper.forLogin(errorOf(429, "login_429.json"))
        assertEquals(900, f.retryAfterSeconds)
        assertEquals("Terlalu banyak percobaan masuk. Silakan coba lagi dalam 15 menit.", f.message)
        assertTrue(f.fieldMessages.isEmpty())
    }

    @Test
    fun login429_withoutRetryAfter_fallsBackToServerMessage() {
        val e = ApiError.Server(429, "Terlalu banyak percobaan masuk. Coba lagi dalam 3 menit.", emptyMap())
        val f = AuthFormMapper.forLogin(e)
        assertNull(f.retryAfterSeconds)
        assertEquals("Terlalu banyak percobaan masuk. Coba lagi dalam 3 menit.", f.message)
    }

    @Test
    fun login429_ignoresBadRetryValues() {
        for (bad in listOf("abc", "0", "-5", "")) {
            val e = ApiError.Server(429, "x", mapOf("retryAfterSeconds" to bad))
            assertNull(bad, AuthFormMapper.forLogin(e).retryAfterSeconds)
        }
        val big = ApiError.Server(429, "x", mapOf("retryAfterSeconds" to "999999"))
        assertEquals(1800, AuthFormMapper.forLogin(big).retryAfterSeconds)
    }

    @Test
    fun register409_putsEmailMessageOnEmailField() {
        val f = AuthFormMapper.forRegister(errorOf(409, "register_dup.409.json"))
        assertEquals("Email sudah terdaftar", f.fieldMessages[AuthField.EMAIL])
        assertNull(f.fieldMessages[AuthField.PASSWORD])
        assertNull(f.fieldMessages[AuthField.NAME])
    }

    @Test
    fun register422_mapsFieldKeys() {
        val f = AuthFormMapper.forRegister(errorOf(422, "register_invalid.422.json"))
        assertEquals("Nama harus 2 sampai 50 karakter", f.fieldMessages[AuthField.NAME])
        assertEquals("Data tidak valid", f.message)
        val multi = ApiError.Server(
            422, "Data tidak valid",
            mapOf("email" to "Format email tidak valid", "password" to "Kata sandi harus 8 sampai 64 karakter", "lain" to "x")
        )
        val m = AuthFormMapper.forRegister(multi)
        assertEquals(2, m.fieldMessages.size)
        assertNotNull(m.fieldMessages[AuthField.EMAIL])
        assertNotNull(m.fieldMessages[AuthField.PASSWORD])
    }

    @Test
    fun networkErrors_useFriendlyUserMessage_noFields() {
        for (e in listOf(ApiError.NoConnection, ApiError.Timeout, ApiError.Malformed)) {
            val f = AuthFormMapper.forLogin(e)
            assertEquals(e.userMessage(), f.message)
            assertTrue(f.fieldMessages.isEmpty())
            assertEquals(e.userMessage(), AuthFormMapper.forRegister(e).message)
        }
        assertTrue(AuthFormMapper.forLogin(ApiError.Server(500, "", emptyMap())).message.isNotBlank())
    }

    @Test
    fun waitText_and_countdownClock() {
        assertEquals("1 detik", AuthFormMapper.waitText(1))
        assertEquals("59 detik", AuthFormMapper.waitText(59))
        assertEquals("1 menit", AuthFormMapper.waitText(60))
        assertEquals("1 menit 30 detik", AuthFormMapper.waitText(90))
        assertEquals("15 menit", AuthFormMapper.waitText(900))
        assertEquals("0:05", AuthFormMapper.countdownClock(5))
        assertEquals("4:30", AuthFormMapper.countdownClock(270))
        assertEquals("15:00", AuthFormMapper.countdownClock(900))
        assertEquals("0:00", AuthFormMapper.countdownClock(-3))
    }

    @Test
    fun feedbackNeverContainsSecrets() {
        val all = listOf(
            AuthFormMapper.forLogin(errorOf(401, "login_bad.401.json")),
            AuthFormMapper.forLogin(errorOf(429, "login_429.json")),
            AuthFormMapper.forRegister(errorOf(409, "register_dup.409.json"))
        )
        for (f in all) {
            assertFalse(f.message.contains("token", ignoreCase = true))
            assertFalse(f.message.contains("Bearer"))
        }
    }
}
