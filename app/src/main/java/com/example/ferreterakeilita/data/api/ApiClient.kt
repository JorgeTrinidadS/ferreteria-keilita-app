package com.example.ferreterakeilita.data.api

import com.example.ferreterakeilita.BuildConfig
import com.example.ferreterakeilita.data.SessionManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    private var baseUrl: String = "http://192.168.1.1:8000/"
    private var token: String   = ""

    private var _service: ApiService? = null

    val service: ApiService
        get() = _service ?: rebuild()

    fun configure(url: String, authToken: String = token) {
        val normalized = url.trimEnd('/') + "/"
        val changed    = normalized != baseUrl || authToken != token
        baseUrl = normalized
        token   = authToken
        if (changed) _service = rebuild()
    }

    fun updateToken(authToken: String) {
        if (authToken != token) {
            token    = authToken
            _service = rebuild()
        }
    }

    fun clearToken() {
        token    = ""
        _service = rebuild()
    }

    private fun rebuild(): ApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder().apply {
                    if (token.isNotEmpty()) addHeader("Authorization", "Bearer $token")
                }.build()
                chain.proceed(req)
            }
            .addInterceptor { chain ->
                val response = chain.proceed(chain.request())
                if (response.code == 401) SessionManager.emitUnauthorized()
                response
            }
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
            .also { _service = it }
    }
}
