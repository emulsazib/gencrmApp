package com.gencrm.android.data.api

import android.content.Context
import com.gencrm.android.data.storage.AuthTokenInterceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.Properties
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private var apiService: ApiService? = null
    private const val DEFAULT_BASE_URL = "http://10.0.2.2:3000/api/"
    
    fun getApiService(context: Context, useMock: Boolean = ApiConfig.USE_MOCK_API): ApiService {
        if (apiService != null && !useMock) {
            return apiService!!
        }
        
        return if (useMock) {
            MockApiService()
        } else {
            val baseUrl = getBaseUrl(context)
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            
            val client = OkHttpClient.Builder()
                .addInterceptor(AuthTokenInterceptor(context))
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()
            
            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
            
            retrofit.create(ApiService::class.java).also { apiService = it }
        }
    }
    
    private fun getBaseUrl(context: Context): String {
        return try {
            val properties = Properties()
            val localProperties = java.io.File(context.filesDir.parentFile, "local.properties")
            if (localProperties.exists()) {
                localProperties.inputStream().use { properties.load(it) }
            }
            properties.getProperty("API_BASE_URL", DEFAULT_BASE_URL)
        } catch (e: Exception) {
            DEFAULT_BASE_URL
        }
    }
    
    fun reset() {
        apiService = null
    }
}

