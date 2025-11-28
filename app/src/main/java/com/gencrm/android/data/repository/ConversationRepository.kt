package com.gencrm.android.data.repository

import android.content.Context
import com.gencrm.android.data.api.RetrofitClient
import com.gencrm.android.data.model.*

class ConversationRepository(private val context: Context, private val useMock: Boolean = true) {
    private val apiService = RetrofitClient.getApiService(context, useMock)
    
    suspend fun getConversations(
        page: Int = 1,
        limit: Int = 50,
        search: String? = null,
        status: String? = null,
        assignedTo: String? = null,
        channel: String? = null
    ): Result<ConversationListResponse> {
        return try {
            val response = apiService.getConversations(page, limit, search, status, assignedTo, channel)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Failed to fetch conversations: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error fetching conversations: ${e.message}", e)
        }
    }
    
    suspend fun createConversation(request: CreateConversationRequest): Result<Conversation> {
        return try {
            val response = apiService.createConversation(request)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Failed to create conversation: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error creating conversation: ${e.message}", e)
        }
    }
    
    suspend fun getMessages(id: String): Result<MessageListResponse> {
        return try {
            val response = apiService.getMessages(id)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Failed to fetch messages: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error fetching messages: ${e.message}", e)
        }
    }
    
    suspend fun sendMessage(id: String, request: SendMessageRequest): Result<Message> {
        return try {
            val response = apiService.sendMessage(id, request)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Failed to send message: ${response.message()}")
            }
        } catch (e: Exception) {
            Result.Error("Error sending message: ${e.message}", e)
        }
    }
}

