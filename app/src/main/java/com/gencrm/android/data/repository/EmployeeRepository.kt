package com.gencrm.android.data.repository

import android.content.Context
import com.gencrm.android.data.api.RetrofitClient
import com.gencrm.android.data.model.*

class EmployeeRepository(private val context: Context, private val useMock: Boolean = true) {
    private val apiService = RetrofitClient.getApiService(context, useMock)
    
    suspend fun getEmployees(page: Int = 1, limit: Int = 50, search: String? = null): Result<EmployeeListResponse> {
        return try {
            val response = apiService.getEmployees(page, limit, search)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Failed to fetch employees: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error fetching employees: ${e.message}", e)
        }
    }
    
    suspend fun createEmployee(request: CreateEmployeeRequest): Result<Employee> {
        return try {
            val response = apiService.createEmployee(request)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Failed to create employee: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error creating employee: ${e.message}", e)
        }
    }
    
    suspend fun updateEmployee(id: String, request: UpdateEmployeeRequest): Result<Employee> {
        return try {
            val response = apiService.updateEmployee(id, request)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Failed to update employee: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error updating employee: ${e.message}", e)
        }
    }
    
    suspend fun deleteEmployee(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteEmployee(id)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                Result.Error("Failed to delete employee: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error deleting employee: ${e.message}", e)
        }
    }
}

