package com.gecesablon.app.core.network

import com.gecesablon.app.data.remote.dto.ApiErrorResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Gelombang1ErrorMappingTest {

    @Test
    fun accountHasActiveOrders_409_readsActiveOrdersCountField() {
        val body = ApiErrorResponse(
            code = ApiErrorMapper.CODE_ACCOUNT_HAS_ACTIVE_ORDERS,
            activeOrdersCount = 3
        )
        val mapped = ApiErrorMapper.mapHttpError(httpCode = 409, body = body)
        assertEquals(MappedApiError.AccountHasActiveOrders(3), mapped)
    }

    @Test
    fun accountHasActiveOrders_409_readsOrderCountFallback() {
        val body = ApiErrorResponse(
            code = ApiErrorMapper.CODE_ACCOUNT_HAS_ACTIVE_ORDERS,
            orderCount = 2
        )
        val mapped = ApiErrorMapper.mapHttpError(httpCode = 409, body = body)
        assertEquals(MappedApiError.AccountHasActiveOrders(2), mapped)
    }

    @Test
    fun accountHasActiveOrders_409_negativeCountClampedToZero() {
        val body = ApiErrorResponse(
            code = ApiErrorMapper.CODE_ACCOUNT_HAS_ACTIVE_ORDERS,
            activeOrdersCount = -1
        )
        val mapped = ApiErrorMapper.mapHttpError(httpCode = 409, body = body)
        assertEquals(MappedApiError.AccountHasActiveOrders(0), mapped)
    }

    @Test
    fun phoneReserved_422_topLevelCode_mapsToPhoneFieldReason() {
        val body = ApiErrorResponse(code = ApiErrorMapper.CODE_PHONE_RESERVED)
        val mapped = ApiErrorMapper.mapHttpError(httpCode = 422, body = body)
        assertTrue(mapped is MappedApiError.ValidationFailed)
        val validation = mapped as MappedApiError.ValidationFailed
        val reasons = ApiErrorMapper.mapValidationErrorCodes(validation.errorCodes)
        assertEquals(ValidationErrorReason.PHONE_RESERVED, reasons["phone"])
    }

    @Test
    fun phoneReserved_422_fieldErrorCodes_mapsToPhoneReserved() {
        val body = ApiErrorResponse(
            errorCodes = mapOf("phone" to listOf("phone_reserved"))
        )
        val mapped = ApiErrorMapper.mapHttpError(httpCode = 422, body = body) as MappedApiError.ValidationFailed
        val reasons = ApiErrorMapper.mapValidationErrorCodes(mapped.errorCodes)
        assertEquals(ValidationErrorReason.PHONE_RESERVED, reasons["phone"])
    }

    @Test
    fun phoneInUseByAccount_422_topLevelCode_mapsToWhatsappFieldReason() {
        val body = ApiErrorResponse(code = ApiErrorMapper.CODE_PHONE_IN_USE_BY_ACCOUNT)
        val mapped = ApiErrorMapper.mapHttpError(httpCode = 422, body = body)
        assertTrue(mapped is MappedApiError.ValidationFailed)
        val validation = mapped as MappedApiError.ValidationFailed
        val reasons = ApiErrorMapper.mapValidationErrorCodes(validation.errorCodes)
        assertEquals(ValidationErrorReason.PHONE_IN_USE_BY_ACCOUNT, reasons["no_whatsapp"])
    }

    @Test
    fun phoneInUseByAccount_422_fieldErrorCodes_mapsToPhoneInUseByAccount() {
        val body = ApiErrorResponse(
            errorCodes = mapOf("no_whatsapp" to listOf("phone_in_use_by_account"))
        )
        val mapped = ApiErrorMapper.mapHttpError(httpCode = 422, body = body) as MappedApiError.ValidationFailed
        val reasons = ApiErrorMapper.mapValidationErrorCodes(mapped.errorCodes)
        assertEquals(ValidationErrorReason.PHONE_IN_USE_BY_ACCOUNT, reasons["no_whatsapp"])
    }

    @Test
    fun deleteAccount_403_mapsToForbidden() {
        val mapped = ApiErrorMapper.mapHttpError(httpCode = 403, body = ApiErrorResponse())
        assertEquals(MappedApiError.Forbidden, mapped)
    }

    @Test
    fun deleteAccount_422_wrongPassword_mapsToCurrentPasswordIncorrect() {
        val body = ApiErrorResponse(
            errorCodes = mapOf("password" to listOf("current_password"))
        )
        val mapped = ApiErrorMapper.mapHttpError(httpCode = 422, body = body) as MappedApiError.ValidationFailed
        val reasons = ApiErrorMapper.mapValidationErrorCodes(mapped.errorCodes)
        assertEquals(ValidationErrorReason.CURRENT_PASSWORD_INCORRECT, reasons["password"])
    }
}
