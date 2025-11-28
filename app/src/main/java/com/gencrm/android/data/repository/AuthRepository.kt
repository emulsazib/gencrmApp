package com.gencrm.android.data.repository

import android.content.Context
import com.gencrm.android.data.api.RetrofitClient
import com.gencrm.android.data.model.LoginRequest
import com.gencrm.android.data.storage.AuthManager

class AuthRepository(private val context: Context, private val useMock: Boolean = true) {
    private val apiService = RetrofitClient.getApiService(context, useMock)
    
    suspend fun login(email: String, password: String, accountType: String?): Result<com.gencrm.android.data.model.LoginResponse> {
        return try {
            val request = LoginRequest(email, password, accountType)
            val response = apiService.login(request)
            if (response.isSuccessful && response.body() != null) {
                val loginResponse = response.body()!!
                AuthManager.saveToken(context, loginResponse.token)
                AuthManager.saveUser(
                    context,
                    loginResponse.user.id ?: "",
                    loginResponse.user.email,
                    loginResponse.user.name
                )
                Result.Success(loginResponse)
            } else {
                Result.Error("Login failed: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Login error: ${e.message}", e)
        }
    }
    
    suspend fun isAuthenticated(): Boolean {
        return AuthManager.isAuthenticated(context)
    }
    
    suspend fun logout() {
        AuthManager.clearAuth(context)
    }
}

