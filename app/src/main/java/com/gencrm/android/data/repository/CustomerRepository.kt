package com.gencrm.android.data.repository

import android.content.Context
import com.gencrm.android.data.api.RetrofitClient
import com.gencrm.android.data.model.*

class CustomerRepository(private val context: Context, private val useMock: Boolean = true) {
    private val apiService = RetrofitClient.getApiService(context, useMock)
    
    suspend fun getCustomers(page: Int = 1, limit: Int = 50, search: String? = null): Result<CustomerListResponse> {
        return try {
            val response = apiService.getCustomers(page, limit, search)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Failed to fetch customers: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error fetching customers: ${e.message}", e)
        }
    }
    
    suspend fun createCustomer(request: CreateCustomerRequest): Result<Customer> {
        return try {
            val response = apiService.createCustomer(request)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Failed to create customer: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error creating customer: ${e.message}", e)
        }
    }
    
    suspend fun updateCustomer(id: String, request: UpdateCustomerRequest): Result<Customer> {
        return try {
            val response = apiService.updateCustomer(id, request)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Failed to update customer: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error updating customer: ${e.message}", e)
        }
    }
    
    suspend fun updateStatus(id: String, status: String): Result<Customer> {
        return updateCustomer(
            id,
            UpdateCustomerRequest(
                fname = null,
                lname = null,
                email = null,
                phone = null,
                location = null,
                status = status
            )
        )
    }
    
    suspend fun deleteCustomer(id: String): Result<Unit> {
        return try {
            val response = apiService.deleteCustomer(id)
            if (response.isSuccessful) {
                Result.Success(Unit)
            } else {
                Result.Error("Failed to delete customer: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error deleting customer: ${e.message}", e)
        }
    }
}

