package com.gecesablon.app.core.network

import com.gecesablon.app.data.remote.dto.ApiErrorResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiErrorMapperTahap9Test {

    @Test
    fun `maps CATEGORY_COLOR_IN_USE with product_count`() {
        val error = ApiErrorMapper.mapHttpError(
            httpCode = 409,
            body = ApiErrorResponse(
                message = "In use",
                code = "CATEGORY_COLOR_IN_USE",
                productCount = 4
            )
        )
        assertEquals(MappedApiError.CategoryColorInUse(4), error)
    }

    @Test
    fun `maps CATEGORY_SIZE_IN_USE with product_count`() {
        val error = ApiErrorMapper.mapHttpError(
            httpCode = 409,
            body = ApiErrorResponse(
                message = "In use",
                code = "CATEGORY_SIZE_IN_USE",
                productCount = 3
            )
        )
        assertEquals(MappedApiError.CategorySizeInUse(3), error)
    }

    @Test
    fun `maps 422 validation errors per column`() {
        val error = ApiErrorMapper.mapHttpError(
            httpCode = 422,
            body = ApiErrorResponse(
                message = "Validation failed",
                errors = mapOf(
                    "lebar_badan" to listOf("Wajib diisi"),
                    "hex" to listOf("Format salah")
                )
            )
        )
        assertTrue(error is MappedApiError.ValidationFailed)
        val fields = (error as MappedApiError.ValidationFailed).fields
        assertEquals(listOf("lebar_badan", "hex"), fields)
    }
}
