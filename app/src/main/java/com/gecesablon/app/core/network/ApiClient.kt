package com.gecesablon.app.core.network

import android.util.Log
import com.gecesablon.app.BuildConfig
import com.gecesablon.app.core.datastore.SessionStore
import com.gecesablon.app.data.remote.GeceRemoteApi
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * ApiClient bertugas mengonfigurasi dan menyediakan instance Retrofit & OkHttpClient
 * untuk komunikasi jaringan dengan backend REST API Laravel GeCe Screen Printing.
 */
object ApiClient {

    val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = false
    }

    private val contentType = "application/json".toMediaType()

    /**
     * Membangun OkHttpClient dengan timeout eksplisit (connect 15 detik, read/write 30 detik),
     * tanpa retry otomatis, bearer token auth interceptor, serta logging aman untuk debug.
     */
    fun createOkHttpClient(
        sessionStore: SessionStore,
        onSessionExpired: () -> Unit = {}
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .addInterceptor(AcceptInterceptor())
            .addInterceptor(AuthInterceptor(sessionStore, onSessionExpired))

        if (BuildConfig.DEBUG) {
            builder.addInterceptor(DebugNetworkLogInterceptor())
        }

        return builder.build()
    }

    /**
     * Mencatat hanya path endpoint dan kelas exception pada build debug
     * tanpa query parameter, body, token, atau data pengguna.
     */
    private class DebugNetworkLogInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
            val request = chain.request()
            val path = request.url.encodedPath
            return try {
                val response = chain.proceed(request)
                Log.d("ApiClient", "${request.method} $path -> ${response.code}")
                response
            } catch (e: IOException) {
                Log.w("ApiClient", "${e::class.java.simpleName} on $path")
                throw e
            }
        }
    }

    /**
     * Membangun Retrofit instance menggunakan BuildConfig.BASE_URL
     * dan kotlinx.serialization converter factory.
     */
    fun createRetrofit(okHttpClient: OkHttpClient): Retrofit {
        val baseUrl = if (BuildConfig.BASE_URL.endsWith("/")) {
            BuildConfig.BASE_URL
        } else {
            "${BuildConfig.BASE_URL}/"
        }

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    /**
     * Menyediakan instance GeceRemoteApi siap pakai.
     */
    fun createGeceRemoteApi(
        sessionStore: SessionStore,
        onSessionExpired: () -> Unit = {}
    ): GeceRemoteApi {
        val client = createOkHttpClient(sessionStore, onSessionExpired)
        val retrofit = createRetrofit(client)
        return retrofit.create(GeceRemoteApi::class.java)
    }
}
