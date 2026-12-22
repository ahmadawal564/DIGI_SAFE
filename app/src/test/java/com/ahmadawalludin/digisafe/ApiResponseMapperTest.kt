package com.ahmadawalludin.digisafe

import com.ahmadawalludin.digisafe.data.remote.ApiEnvelope
import com.ahmadawalludin.digisafe.data.remote.ApiError
import com.ahmadawalludin.digisafe.data.remote.ApiResponseMapper
import com.ahmadawalludin.digisafe.data.remote.ApiResult
import com.ahmadawalludin.digisafe.data.remote.HealthData
import com.google.gson.JsonSyntaxException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ApiResponseMapperTest {

    private val ok = ApiEnvelope(true, "OK", HealthData("digi-safe-api", "v1", "8.2.12"))

    @Test
    fun success2xx_returnsData() {
        val r = ApiResponseMapper.fromHttp(200, ok, null)
        assertEquals(HealthData("digi-safe-api", "v1", "8.2.12"), r.getOrNull())
    }

    @Test
    fun success2xx_withoutBodyOrData_isMalformed() {
        assertEquals(ApiError.Malformed, ApiResponseMapper.fromHttp<HealthData>(200, null, null).errorOrNull())
        val noData = ApiEnvelope<HealthData>(true, "OK", null)
        assertEquals(ApiError.Malformed, ApiResponseMapper.fromHttp(200, noData, null).errorOrNull())
    }

    @Test
    fun serverError_readsMessageAndFieldErrors() {
        val text = """{"success":false,"message":"Email sudah terdaftar","errors":{"email":"Email sudah terdaftar"}}"""
        val error = ApiResponseMapper.fromHttp<HealthData>(409, null, text).errorOrNull() as ApiError.Server
        assertEquals(409, error.httpCode)
        assertEquals("Email sudah terdaftar", error.serverMessage)
        assertEquals(mapOf("email" to "Email sudah terdaftar"), error.fieldErrors)
        assertTrue(error.isConflict)
        assertFalse(error.isUnauthorized)
        assertEquals("Email sudah terdaftar", error.userMessage())
    }

    @Test
    fun unauthorized401_isDetected() {
        val text = """{"success":false,"message":"Sesi berakhir, silakan masuk lagi"}"""
        val error = ApiResponseMapper.fromHttp<HealthData>(401, null, text).errorOrNull()!!
        assertTrue(error.isUnauthorized)
        assertEquals("Sesi berakhir, silakan masuk lagi", error.userMessage())
    }

    @Test
    fun htmlErrorPage_keepsHttpCode_andGivesHelpfulMessage() {
        val html = "<html><body><h1>Object not found!</h1></body></html>"
        val error = ApiResponseMapper.fromHttp<HealthData>(404, null, html).errorOrNull() as ApiError.Server
        assertEquals(404, error.httpCode)
        assertEquals("", error.serverMessage)
        assertTrue(error.userMessage().contains("404"))
        assertTrue(error.fieldErrors.isEmpty())
    }

    @Test
    fun emptyErrorBody_5xx_usesServerMessage() {
        val error = ApiResponseMapper.fromHttp<HealthData>(500, null, null).errorOrNull()!!
        assertEquals("Terjadi kesalahan pada server.", error.userMessage())
        assertNull(ApiResult.Success(1).errorOrNull())
    }

    @Test
    fun throwables_areMapped() {
        assertEquals(ApiError.Timeout, ApiResponseMapper.fromThrowable(SocketTimeoutException("timeout")))
        assertEquals(ApiError.NoConnection, ApiResponseMapper.fromThrowable(ConnectException("refused")))
        assertEquals(ApiError.NoConnection, ApiResponseMapper.fromThrowable(UnknownHostException("host")))
        assertEquals(ApiError.NoConnection, ApiResponseMapper.fromThrowable(IOException("putus")))
        assertEquals(ApiError.Malformed, ApiResponseMapper.fromThrowable(JsonSyntaxException("rusak")))
        assertTrue(ApiResponseMapper.fromThrowable(IllegalStateException("x")) is ApiError.Unknown)
    }

    @Test
    fun userMessages_neverEmpty_andMapWorks() {
        val errors = listOf(
            ApiError.NotLoggedIn, ApiError.NoConnection, ApiError.Timeout, ApiError.Malformed,
            ApiError.Unknown("x"), ApiError.Server(418, "", emptyMap())
        )
        errors.forEach { assertTrue(it.userMessage().isNotBlank()) }
        val mapped = ApiResult.Success(2).map { it * 3 }
        assertEquals(6, mapped.getOrNull())
        val failed: ApiResult<Int> = ApiResult.Failure(ApiError.Timeout)
        assertEquals(ApiError.Timeout, failed.map { it + 1 }.errorOrNull())
    }
}
