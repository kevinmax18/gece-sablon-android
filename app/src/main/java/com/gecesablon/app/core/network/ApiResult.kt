package com.gecesablon.app.core.network

import android.util.Log
import com.gecesablon.app.BuildConfig
import com.gecesablon.app.core.util.Resource
import com.gecesablon.app.data.remote.dto.ApiEnvelope
import com.gecesablon.app.data.remote.dto.ApiErrorResponse
import com.gecesablon.app.data.remote.dto.PaginatedResponse
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Hasil pemanggilan API terstruktur beserta objek [MappedApiError] agar pemanggil
 * (mis. RemoteAuthRepository) dapat menangani error bisnis spesifik seperti EMAIL_NOT_VERIFIED.
 */
sealed class ApiCallOutcome<out T> {
    data class Success<T>(val data: T) : ApiCallOutcome<T>()
    data class Error(
        val mapped: MappedApiError,
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : ApiCallOutcome<Nothing>()
}

/**
 * Helper pembungkus pemanggilan Retrofit API yang mengembalikan payload data di dalam ApiEnvelope.
 * Tidak pernah melempar exception ke luar repository.
 * Seluruh error dipetakan ke pesan terlokalisasi ramah pengguna.
 */
suspend fun <T> safeApiCall(
    apiCall: suspend () -> ApiEnvelope<T>
): Resource<T> = when (val outcome = safeApiCallDetailed(apiCall = apiCall)) {
    is ApiCallOutcome.Success -> Resource.Success(outcome.data)
    is ApiCallOutcome.Error -> Resource.Error(outcome.message, outcome.fieldErrors)
}

suspend fun <T> safeApiCallDetailed(
    isPublicAuthEndpoint: Boolean = false,
    apiCall: suspend () -> ApiEnvelope<T>
): ApiCallOutcome<T> {
    return try {
        val response = apiCall()
        if (response.success) {
            val data = response.data
            if (data != null) {
                ApiCallOutcome.Success(data)
            } else {
                val mapped = MappedApiError.NotFound
                ApiCallOutcome.Error(mapped, ApiErrorStringResolver.resolve(mapped))
            }
        } else {
            val mapped = MappedApiError.Unknown()
            ApiCallOutcome.Error(mapped, ApiErrorStringResolver.resolve(mapped))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        if (BuildConfig.DEBUG) {
            val path = e.response()?.raw()?.request?.url?.encodedPath ?: "unknown"
            Log.w("ApiResult", "HTTP ${e.code()} on $path")
        }
        handleHttpExceptionDetailed(e, isPublicAuthEndpoint)
    } catch (e: SerializationException) {
        if (BuildConfig.DEBUG) {
            Log.w("ApiResult", "Parse failure: ${e::class.java.simpleName}")
        }
        val mapped = ApiErrorMapper.mapThrowable(e)
        ApiCallOutcome.Error(mapped, ApiErrorStringResolver.resolve(mapped))
    } catch (e: SocketTimeoutException) {
        val mapped = ApiErrorMapper.mapThrowable(e)
        ApiCallOutcome.Error(mapped, ApiErrorStringResolver.resolve(mapped))
    } catch (e: IOException) {
        val mapped = ApiErrorMapper.mapThrowable(e)
        ApiCallOutcome.Error(mapped, ApiErrorStringResolver.resolve(mapped))
    } catch (e: Exception) {
        if (BuildConfig.DEBUG) {
            Log.w("ApiResult", "Unexpected failure: ${e::class.java.simpleName}")
        }
        val mapped = MappedApiError.Unknown()
        ApiCallOutcome.Error(mapped, ApiErrorStringResolver.resolve(mapped))
    }
}

/**
 * Helper pembungkus pemanggilan Retrofit API untuk endpoint tanpa payload data (seperti logout).
 * Mengembalikan Resource.Success(Unit) jika response.success bernilai true.
 */
suspend fun <T> safeApiCallUnit(
    apiCall: suspend () -> ApiEnvelope<T>
): Resource<Unit> = when (val outcome = safeApiCallUnitDetailed(apiCall = apiCall)) {
    is ApiCallOutcome.Success -> Resource.Success(Unit)
    is ApiCallOutcome.Error -> Resource.Error(outcome.message, outcome.fieldErrors)
}

suspend fun <T> safeApiCallUnitDetailed(
    isPublicAuthEndpoint: Boolean = false,
    apiCall: suspend () -> ApiEnvelope<T>
): ApiCallOutcome<Unit> {
    return try {
        val response = apiCall()
        if (response.success) {
            ApiCallOutcome.Success(Unit)
        } else {
            val mapped = MappedApiError.Unknown()
            ApiCallOutcome.Error(mapped, ApiErrorStringResolver.resolve(mapped))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        if (BuildConfig.DEBUG) {
            val path = e.response()?.raw()?.request?.url?.encodedPath ?: "unknown"
            Log.w("ApiResult", "HTTP ${e.code()} on $path")
        }
        handleHttpExceptionDetailed(e, isPublicAuthEndpoint)
    } catch (e: SerializationException) {
        if (BuildConfig.DEBUG) {
            Log.w("ApiResult", "Parse failure: ${e::class.java.simpleName}")
        }
        val mapped = ApiErrorMapper.mapThrowable(e)
        ApiCallOutcome.Error(mapped, ApiErrorStringResolver.resolve(mapped))
    } catch (e: SocketTimeoutException) {
        val mapped = ApiErrorMapper.mapThrowable(e)
        ApiCallOutcome.Error(mapped, ApiErrorStringResolver.resolve(mapped))
    } catch (e: IOException) {
        val mapped = ApiErrorMapper.mapThrowable(e)
        ApiCallOutcome.Error(mapped, ApiErrorStringResolver.resolve(mapped))
    } catch (e: Exception) {
        if (BuildConfig.DEBUG) {
            Log.w("ApiResult", "Unexpected failure: ${e::class.java.simpleName}")
        }
        val mapped = MappedApiError.Unknown()
        ApiCallOutcome.Error(mapped, ApiErrorStringResolver.resolve(mapped))
    }
}

/**
 * Pemetaan status kode HTTP dan parsing body error dari Laravel.
 */
private fun handleHttpExceptionDetailed(
    e: HttpException,
    isPublicAuthEndpoint: Boolean
): ApiCallOutcome.Error {
    val parsedError = parseErrorBody(e)
    val mapped = ApiErrorMapper.mapHttpError(e.code(), parsedError, isPublicAuthEndpoint)
    return ApiCallOutcome.Error(
        mapped = mapped,
        message = ApiErrorStringResolver.resolve(mapped),
        fieldErrors = ApiErrorStringResolver.resolveFieldErrors(mapped)
    )
}

/**
 * Mencoba mengekstrak body JSON error dari HttpException.
 */
private fun parseErrorBody(e: HttpException): ApiErrorResponse? {
    return try {
        val raw = e.response()?.errorBody()?.string()
        if (!raw.isNullOrBlank()) {
            ApiClient.json.decodeFromString<ApiErrorResponse>(raw)
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

/**
 * Helper generik untuk mengambil seluruh data dari endpoint berpaginasi Laravel ($query->paginate()).
 * Memanggil [fetchPage] berulang kali dari halaman 1 hingga [PaginatedResponse.lastPage]
 * dan menggabungkan seluruh item menjadi satu [List].
 *
 * @param fetchPage Lambda yang memanggil endpoint untuk halaman tertentu
 * @return Resource.Success berisi gabungan seluruh item, atau Resource.Error jika salah satu halaman gagal
 */
suspend fun <T> fetchAllPages(
    fetchPage: suspend (page: Int) -> Resource<PaginatedResponse<T>>
): Resource<List<T>> {
    val allItems = mutableListOf<T>()
    var currentPage = 1
    var lastPage = 1

    do {
        when (val result = fetchPage(currentPage)) {
            is Resource.Loading -> {
                // Abaikan intermediate loading
            }
            is Resource.Error -> {
                return Resource.Error(result.message, result.fieldErrors)
            }
            is Resource.Success -> {
                val pagination = result.data
                allItems.addAll(pagination.data)
                lastPage = pagination.lastPage ?: currentPage
                currentPage++
            }
        }
    } while (currentPage <= lastPage)

    return Resource.Success(allItems)
}
