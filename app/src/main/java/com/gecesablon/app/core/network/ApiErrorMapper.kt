package com.gecesablon.app.core.network

import com.gecesablon.app.data.remote.dto.ApiErrorResponse
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.UnknownServiceException

/**
 * Representasi terstruktur dari error API tanpa menampilkan pesan mentah server.
 */
sealed class MappedApiError {
    data object SessionExpired : MappedApiError()
    data object Forbidden : MappedApiError()
    data object NotFound : MappedApiError()
    data class CategoryInUse(val productCount: Int) : MappedApiError()
    data class CategoryColorInUse(val productCount: Int) : MappedApiError()
    data class CategorySizeInUse(val productCount: Int) : MappedApiError()
    data object MaxActiveSlidesReached : MappedApiError()
    data object InvalidOrLargeImage : MappedApiError()
    data class ValidationFailed(val fields: List<String>) : MappedApiError()
    data object ServerError : MappedApiError()
    data object Timeout : MappedApiError()
    data object CleartextBlocked : MappedApiError()
    data object ConnectionRefused : MappedApiError()
    data object UnknownHost : MappedApiError()
    data object NoConnection : MappedApiError()
    data class Unknown(val httpCode: Int? = null) : MappedApiError()
}

/**
 * Pemetaan murni status HTTP, kode error bisnis Laravel, dan error jaringan ke [MappedApiError].
 * Tanpa dependensi Android agar dapat diuji secara deterministik dengan JUnit.
 */
object ApiErrorMapper {

    const val CODE_CATEGORY_IN_USE = "CATEGORY_IN_USE"
    const val CODE_CATEGORY_COLOR_IN_USE = "CATEGORY_COLOR_IN_USE"
    const val CODE_CATEGORY_SIZE_IN_USE = "CATEGORY_SIZE_IN_USE"
    const val CODE_MAX_ACTIVE_SLIDES_REACHED = "MAX_ACTIVE_SLIDES_REACHED"

    fun mapHttpError(httpCode: Int, body: ApiErrorResponse?): MappedApiError {
        val customCode = body?.code?.trim()?.uppercase()
        if (customCode == CODE_CATEGORY_IN_USE) {
            return MappedApiError.CategoryInUse(productCount = (body.productCount ?: 0).coerceAtLeast(0))
        }
        if (customCode == CODE_CATEGORY_COLOR_IN_USE) {
            return MappedApiError.CategoryColorInUse(productCount = (body.productCount ?: 0).coerceAtLeast(0))
        }
        if (customCode == CODE_CATEGORY_SIZE_IN_USE) {
            return MappedApiError.CategorySizeInUse(productCount = (body.productCount ?: 0).coerceAtLeast(0))
        }
        if (customCode == CODE_MAX_ACTIVE_SLIDES_REACHED) {
            return MappedApiError.MaxActiveSlidesReached
        }

        return when (httpCode) {
            401 -> MappedApiError.SessionExpired
            403 -> MappedApiError.Forbidden
            404 -> MappedApiError.NotFound
            409 -> {
                if (body?.productCount != null) {
                    MappedApiError.CategoryInUse(productCount = body.productCount.coerceAtLeast(0))
                } else {
                    MappedApiError.Unknown(httpCode)
                }
            }
            413 -> MappedApiError.InvalidOrLargeImage
            422 -> {
                val fieldKeys = body?.errors?.keys?.toList().orEmpty()
                if (fieldKeys.size == 1 && fieldKeys.first() == "image") {
                    MappedApiError.InvalidOrLargeImage
                } else {
                    MappedApiError.ValidationFailed(fieldKeys)
                }
            }
            in 500..599 -> MappedApiError.ServerError
            else -> MappedApiError.Unknown(httpCode)
        }
    }

    fun mapThrowable(throwable: Throwable): MappedApiError {
        return when (throwable) {
            is SocketTimeoutException -> MappedApiError.Timeout
            is UnknownServiceException -> MappedApiError.CleartextBlocked
            is ConnectException -> MappedApiError.ConnectionRefused
            is UnknownHostException -> MappedApiError.UnknownHost
            is IOException -> MappedApiError.NoConnection
            else -> MappedApiError.Unknown()
        }
    }
}
