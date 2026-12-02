package com.gecesablon.app.core.network

import com.gecesablon.app.data.remote.dto.ApiErrorResponse
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

class   ApiErrorMapperTest {

    @Test
    fun testMapHttpError401ReturnsSessionExpired() {
        val result = ApiErrorMapper.mapHttpError(401, ApiErrorResponse(message = "Unauthenticated."))
        assertEquals(MappedApiError.SessionExpired, result)
    }

    @Test
    fun testMapHttpError403ReturnsForbidden() {
        val result = ApiErrorMapper.mapHttpError(403, ApiErrorResponse(message = "Forbidden"))
        assertEquals(MappedApiError.Forbidden, result)
    }

    @Test
    fun testMapHttpError404ReturnsNotFound() {
        val result = ApiErrorMapper.mapHttpError(404, ApiErrorResponse(message = "Not found"))
        assertEquals(MappedApiError.NotFound, result)
    }

    @Test
    fun testMapHttpError409CategoryInUseIncludesProductCount() {
        val body = ApiErrorResponse(
            success = false,
            message = "Kategori masih digunakan.",
            code = "CATEGORY_IN_USE",
            productCount = 5
        )
        val result = ApiErrorMapper.mapHttpError(409, body)
        assertEquals(MappedApiError.CategoryInUse(5), result)
    }

    @Test
    fun testMapHttpError422MaxActiveSlidesReached() {
        val body = ApiErrorResponse(
            success = false,
            message = "Maksimal 6 slide aktif.",
            code = "MAX_ACTIVE_SLIDES_REACHED"
        )
        val result = ApiErrorMapper.mapHttpError(422, body)
        assertEquals(MappedApiError.MaxActiveSlidesReached, result)
    }

    @Test
    fun testMapHttpError422LaravelValidationMapsFields() {
        val body = ApiErrorResponse(
            message = "The given data was invalid.",
            errors = mapOf(
                "nama_workshop" to listOf("The nama workshop field is required."),
                "no_whatsapp" to listOf("Invalid phone.")
            )
        )
        val result = ApiErrorMapper.mapHttpError(422, body)
        assertEquals(MappedApiError.ValidationFailed(listOf("nama_workshop", "no_whatsapp")), result)
    }

    @Test
    fun testMapHttpError422ImageErrorMapsToInvalidOrLargeImage() {
        val body = ApiErrorResponse(
            message = "Validation failed",
            errors = mapOf("image" to listOf("The image must not be greater than 10240 kilobytes."))
        )
        val result = ApiErrorMapper.mapHttpError(422, body)
        assertEquals(MappedApiError.InvalidOrLargeImage, result)
    }

    @Test
    fun testMapHttpError413MapsToInvalidOrLargeImage() {
        val result = ApiErrorMapper.mapHttpError(413, null)
        assertEquals(MappedApiError.InvalidOrLargeImage, result)
    }

    @Test
    fun testMapHttpError500MapsToServerError() {
        val result = ApiErrorMapper.mapHttpError(500, null)
        assertEquals(MappedApiError.ServerError, result)
    }

    @Test
    fun testMapThrowableNetworkErrors() {
        assertEquals(MappedApiError.Timeout, ApiErrorMapper.mapThrowable(SocketTimeoutException("timeout")))
        assertEquals(MappedApiError.NoConnection, ApiErrorMapper.mapThrowable(IOException("offline")))
    }
}
