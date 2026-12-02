package com.gecesablon.app.core.network

import com.gecesablon.app.data.remote.dto.ApiErrorResponse
import com.gecesablon.app.data.remote.dto.CreateAdminAccountRequestDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminAccountDtoAndErrorMapperTest {

    @Test
    fun `mapHttpError 422 maps phone and password field keys`() {
        val body = ApiErrorResponse(
            success = false,
            message = "Validation failed",
            errors = mapOf(
                "phone" to listOf("Nomor HP sudah terdaftar."),
                "password" to listOf("Kata sandi minimal 8 karakter.")
            )
        )

        val mapped = ApiErrorMapper.mapHttpError(422, body)
        assertTrue(mapped is MappedApiError.ValidationFailed)
        val validation = mapped as MappedApiError.ValidationFailed
        assertEquals(listOf("phone", "password"), validation.fields)
    }

    @Test
    fun `CreateAdminAccountRequestDto serializes expected field names`() {
        val dto = CreateAdminAccountRequestDto(
            name = "Adi",
            email = "adi@gece.test",
            phone = "0871234567890",
            password = "secret-password"
        )
        val json = Json.encodeToString(dto)
        assertTrue(json.contains("\"name\":\"Adi\""))
        assertTrue(json.contains("\"email\":\"adi@gece.test\""))
        assertTrue(json.contains("\"phone\":\"0871234567890\""))
        assertTrue(json.contains("\"password\":\"secret-password\""))
    }
}
