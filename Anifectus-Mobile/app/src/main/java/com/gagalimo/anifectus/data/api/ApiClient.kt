package com.gagalimo.anifectus.data.api

import android.content.Context
import com.gagalimo.anifectus.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    @Volatile
    private var instance: AnifectusApiService? = null
    private var currentBaseUrl: String? = null

    fun getService(context: Context): AnifectusApiService {
        val tokenManager = TokenManager(context)
        val baseUrl = runBlocking { tokenManager.getBaseUrl() }

        return instance?.takeIf { currentBaseUrl == baseUrl } ?: synchronized(this) {
            instance?.takeIf { currentBaseUrl == baseUrl } ?: buildService(tokenManager, baseUrl).also {
                instance = it
                currentBaseUrl = baseUrl
            }
        }
    }

    private fun buildService(tokenManager: TokenManager, baseUrl: String): AnifectusApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AnifectusApiService::class.java)
    }

    fun resetService() {
        synchronized(this) {
            instance = null
            currentBaseUrl = null
        }
    }
}
