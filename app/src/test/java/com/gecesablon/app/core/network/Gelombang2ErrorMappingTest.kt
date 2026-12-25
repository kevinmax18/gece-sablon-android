package com.gecesablon.app.core.network

import com.gecesablon.app.data.remote.dto.ApiErrorResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class Gelombang2ErrorMappingTest {

    @Test
    fun lastActivePrintSize_422_mapsToLastActivePrintSize() {
        val body = ApiErrorResponse(
            code = ApiErrorMapper.CODE_LAST_ACTIVE_PRINT_SIZE
        )
        val mapped = ApiErrorMapper.mapHttpError(httpCode = 422, body = body)
        assertEquals(MappedApiError.LastActivePrintSize, mapped)
    }

    @Test
    fun lastActivePrintSize_lowercaseCode_mapsToLastActivePrintSize() {
        val body = ApiErrorResponse(
            code = "last_active_print_size"
        )
        val mapped = ApiErrorMapper.mapHttpError(httpCode = 422, body = body)
        assertEquals(MappedApiError.LastActivePrintSize, mapped)
    }
}
