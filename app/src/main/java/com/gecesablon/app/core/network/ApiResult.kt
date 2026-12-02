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
 * Helper pembungkus pemanggilan Retrofit API yang mengembalikan payload data di dalam ApiEnvelope.
 * Tidak pernah melempar exception ke luar repository.
 * Seluruh error dipetakan ke pesan berbahasa Indonesia ramah pengguna.
 */
suspend fun <T> safeApiCall(
    apiCall: suspend () -> ApiEnvelope<T>
): Resource<T> {
    return try {
        val response = apiCall()
        if (response.success) {
            val data = response.data
            if (data != null) {
                Resource.Success(data)
            } else {
                Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.NotFound))
            }
        } else {
            Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Unknown()))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        if (BuildConfig.DEBUG) {
            // TODO: hapus setelah penyebab ditemukan
            val path = e.response()?.raw()?.request?.url?.encodedPath ?: "unknown"
            Log.w("ApiResult", "HTTP ${e.code()} on $path")
        }
        handleHttpException(e)
    } catch (e: SerializationException) {
        if (BuildConfig.DEBUG) {
            // TODO: hapus setelah penyebab ditemukan
            Log.w("ApiResult", "Parse failure: ${e::class.java.simpleName}")
        }
        Resource.Error(ApiErrorStringResolver.resolve(ApiErrorMapper.mapThrowable(e)))
    } catch (e: SocketTimeoutException) {
        Resource.Error(ApiErrorStringResolver.resolve(ApiErrorMapper.mapThrowable(e)))
    } catch (e: IOException) {
        Resource.Error(ApiErrorStringResolver.resolve(ApiErrorMapper.mapThrowable(e)))
    } catch (e: Exception) {
        if (BuildConfig.DEBUG) {
            // TODO: hapus setelah penyebab ditemukan
            Log.w("ApiResult", "Unexpected failure: ${e::class.java.simpleName}")
        }
        Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Unknown()))
    }
}

/**
 * Helper pembungkus pemanggilan Retrofit API untuk endpoint tanpa payload data (seperti logout).
 * Mengembalikan Resource.Success(Unit) jika response.success bernilai true.
 */
suspend fun <T> safeApiCallUnit(
    apiCall: suspend () -> ApiEnvelope<T>
): Resource<Unit> {
    return try {
        val response = apiCall()
        if (response.success) {
            Resource.Success(Unit)
        } else {
            Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Unknown()))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        if (BuildConfig.DEBUG) {
            // TODO: hapus setelah penyebab ditemukan
            val path = e.response()?.raw()?.request?.url?.encodedPath ?: "unknown"
            Log.w("ApiResult", "HTTP ${e.code()} on $path")
        }
        handleHttpException(e)
    } catch (e: SerializationException) {
        if (BuildConfig.DEBUG) {
            // TODO: hapus setelah penyebab ditemukan
            Log.w("ApiResult", "Parse failure: ${e::class.java.simpleName}")
        }
        Resource.Error(ApiErrorStringResolver.resolve(ApiErrorMapper.mapThrowable(e)))
    } catch (e: SocketTimeoutException) {
        Resource.Error(ApiErrorStringResolver.resolve(ApiErrorMapper.mapThrowable(e)))
    } catch (e: IOException) {
        Resource.Error(ApiErrorStringResolver.resolve(ApiErrorMapper.mapThrowable(e)))
    } catch (e: Exception) {
        if (BuildConfig.DEBUG) {
            // TODO: hapus setelah penyebab ditemukan
            Log.w("ApiResult", "Unexpected failure: ${e::class.java.simpleName}")
        }
        Resource.Error(ApiErrorStringResolver.resolve(MappedApiError.Unknown()))
    }
}

/**
 * Pemetaan status kode HTTP dan parsing body error dari Laravel.
 */
private fun handleHttpException(e: HttpException): Resource.Error {
    val parsedError = parseErrorBody(e)
    val mapped = ApiErrorMapper.mapHttpError(e.code(), parsedError)
    return Resource.Error(ApiErrorStringResolver.resolve(mapped))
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
                return Resource.Error(result.message)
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
