package com.gencrm.android.data.storage

import android.content.Context
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthTokenInterceptor(private val context: Context) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        // Skip auth for login endpoint
        if (request.url.encodedPath.contains("/auth/login")) {
            return chain.proceed(request)
        }
        
        // Add token to request
        val token = runBlocking { AuthManager.getToken(context) }
        val newRequest = if (token != null) {
            request.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }
        
        val response = chain.proceed(newRequest)
        
        // Handle 401 Unauthorized
        if (response.code == 401) {
            runBlocking { AuthManager.clearAuth(context) }
        }
        
        return response
    }
}

