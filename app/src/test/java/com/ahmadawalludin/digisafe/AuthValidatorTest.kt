package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.auth.AuthError
import com.ahmadawalludin.digisafe.data.auth.AuthValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun email_valid() {
        assertNull(AuthValidator.validateEmail("awal@email.com"))
        assertNull(AuthValidator.validateEmail("  nama.belakang+tag@kampus.ac.id  "))
    }

    @Test
    fun email_kosongDanSalah() {
        assertEquals(AuthError.EMAIL_EMPTY, AuthValidator.validateEmail("   "))
        assertEquals(AuthError.EMAIL_INVALID, AuthValidator.validateEmail("awal"))
        assertEquals(AuthError.EMAIL_INVALID, AuthValidator.validateEmail("awal@email"))
        assertEquals(AuthError.EMAIL_INVALID, AuthValidator.validateEmail("awal@@email.com"))
        assertEquals(AuthError.EMAIL_INVALID, AuthValidator.validateEmail("a..b@email.com"))
    }

    @Test
    fun passwordBaru() {
        assertNull(AuthValidator.validateNewPassword("abc12345"))
        assertEquals(AuthError.PASSWORD_EMPTY, AuthValidator.validateNewPassword(""))
        assertEquals(AuthError.PASSWORD_TOO_SHORT, AuthValidator.validateNewPassword("abc123"))
        assertEquals(AuthError.PASSWORD_WEAK, AuthValidator.validateNewPassword("abcdefgh"))
        assertEquals(AuthError.PASSWORD_WEAK, AuthValidator.validateNewPassword("12345678"))
        assertEquals(AuthError.PASSWORD_TOO_LONG, AuthValidator.validateNewPassword("a1".repeat(33)))
    }

    @Test
    fun passwordLogin() {
        assertNull(AuthValidator.validateLoginPassword("x"))
        assertEquals(AuthError.PASSWORD_EMPTY, AuthValidator.validateLoginPassword(""))
    }

    @Test
    fun nama() {
        assertNull(AuthValidator.validateName("Awal"))
        assertEquals(AuthError.NAME_EMPTY, AuthValidator.validateName("  "))
        assertEquals(AuthError.NAME_TOO_SHORT, AuthValidator.validateName("A"))
        assertEquals(AuthError.NAME_TOO_LONG, AuthValidator.validateName("a".repeat(51)))
    }

    @Test
    fun konfirmasi() {
        assertNull(AuthValidator.validateConfirm("abc12345", "abc12345"))
        assertEquals(AuthError.CONFIRM_EMPTY, AuthValidator.validateConfirm("abc12345", ""))
        assertEquals(AuthError.CONFIRM_MISMATCH, AuthValidator.validateConfirm("abc12345", "abc12346"))
    }
}
