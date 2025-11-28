package com.gencrm.android.data.api

import com.gencrm.android.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    
    // Auth
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    
    // Customers
    @GET("customer/all")
    suspend fun getCustomers(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("search") search: String? = null
    ): Response<CustomerListResponse>
    
    @POST("customer/create")
    suspend fun createCustomer(@Body request: CreateCustomerRequest): Response<Customer>
    
    @PUT("customer/{id}")
    suspend fun updateCustomer(
        @Path("id") id: String,
        @Body request: UpdateCustomerRequest
    ): Response<Customer>
    
    @DELETE("customer/{id}")
    suspend fun deleteCustomer(@Path("id") id: String): Response<Unit>
    
    // Employees (Accounts)
    @GET("employee/all")
    suspend fun getEmployees(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("search") search: String? = null
    ): Response<EmployeeListResponse>
    
    @POST("employee/create")
    suspend fun createEmployee(@Body request: CreateEmployeeRequest): Response<Employee>
    
    @PUT("employee/{id}")
    suspend fun updateEmployee(
        @Path("id") id: String,
        @Body request: UpdateEmployeeRequest
    ): Response<Employee>
    
    @DELETE("employee/{id}")
    suspend fun deleteEmployee(@Path("id") id: String): Response<Unit>
    
    // Conversations
    @GET("conversation")
    suspend fun getConversations(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("assignedTo") assignedTo: String? = null,
        @Query("channel") channel: String? = null
    ): Response<ConversationListResponse>
    
    @POST("conversation")
    suspend fun createConversation(@Body request: CreateConversationRequest): Response<Conversation>
    
    @GET("conversation/{id}/messages")
    suspend fun getMessages(@Path("id") id: String): Response<MessageListResponse>
    
    @POST("conversation/{id}/message")
    suspend fun sendMessage(
        @Path("id") id: String,
        @Body request: SendMessageRequest
    ): Response<Message>
}

