package com.gencrm.android.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gencrm.android.data.model.*
import com.gencrm.android.data.api.ApiConfig
import com.gencrm.android.data.repository.ConversationRepository
import com.gencrm.android.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*

data class ConversationUiState(
    val conversations: List<Conversation> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = ""
)

data class ConversationDetailUiState(
    val conversation: Conversation? = null,
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMessages: Boolean = false,
    val errorMessage: String? = null,
    val sendingMessage: Boolean = false
)

class ConversationViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ConversationRepository(application, useMock = ApiConfig.USE_MOCK_API)
    
    private val _uiState = MutableStateFlow(ConversationUiState())
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()
    
    private val _detailUiState = MutableStateFlow(ConversationDetailUiState())
    val detailUiState: StateFlow<ConversationDetailUiState> = _detailUiState.asStateFlow()
    
    init {
        loadConversations()
    }
    
    fun loadConversations(search: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            when (val result = repository.getConversations(search = search)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        conversations = result.data.conversations ?: emptyList(),
                        isLoading = false,
                        searchQuery = search ?: ""
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                else -> {}
            }
        }
    }
    
    fun createConversation(
        customerEmail: String,
        customerName: String,
        customerId: String?,
        channel: String,
        priority: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            val timestamp = System.currentTimeMillis()
            val normalizedEmail = customerEmail.lowercase()
                .replace("@", "_")
                .replace(".", "_")
                .replace(Regex("[^a-z0-9_]"), "_")
            val conversationId = "conv_${timestamp}_${normalizedEmail}"
            
            val request = CreateConversationRequest(
                conversationId = conversationId,
                customerEmail = customerEmail,
                customerName = customerName,
                customerId = customerId,
                channel = channel,
                priority = priority,
                status = "Open"
            )
            
            when (val result = repository.createConversation(request)) {
                is Result.Success -> {
                    loadConversations(_uiState.value.searchQuery.takeIf { it.isNotEmpty() })
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                else -> {}
            }
        }
    }
    
    fun loadConversationDetail(conversationId: String) {
        viewModelScope.launch {
            _detailUiState.value = _detailUiState.value.copy(
                isLoading = true,
                isLoadingMessages = true,
                errorMessage = null
            )
            
            // Find conversation in list
            val conversation = _uiState.value.conversations.find { it._id == conversationId }
            if (conversation != null) {
                _detailUiState.value = _detailUiState.value.copy(conversation = conversation)
            }
            
            // Load messages
            when (val result = repository.getMessages(conversationId)) {
                is Result.Success -> {
                    _detailUiState.value = _detailUiState.value.copy(
                        messages = result.data.messages?.sortedByDescending { it.timestamp } ?: emptyList(),
                        isLoading = false,
                        isLoadingMessages = false
                    )
                }
                is Result.Error -> {
                    _detailUiState.value = _detailUiState.value.copy(
                        isLoading = false,
                        isLoadingMessages = false,
                        errorMessage = result.message
                    )
                }
                else -> {}
            }
        }
    }
    
    fun sendMessage(conversationId: String, text: String) {
        viewModelScope.launch {
            _detailUiState.value = _detailUiState.value.copy(
                sendingMessage = true,
                errorMessage = null
            )
            
            val request = SendMessageRequest(text = text, senderType = "agent")
            when (val result = repository.sendMessage(conversationId, request)) {
                is Result.Success -> {
                    // Reload messages
                    loadConversationDetail(conversationId)
                    // Reload conversations list
                    loadConversations(_uiState.value.searchQuery.takeIf { it.isNotEmpty() })
                }
                is Result.Error -> {
                    _detailUiState.value = _detailUiState.value.copy(
                        sendingMessage = false,
                        errorMessage = result.message
                    )
                }
                else -> {}
            }
        }
    }
    
    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        loadConversations(query.takeIf { it.isNotEmpty() })
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
        _detailUiState.value = _detailUiState.value.copy(errorMessage = null)
    }
    
    val filteredConversations: List<Conversation>
        get() {
            val query = _uiState.value.searchQuery.lowercase()
            if (query.isEmpty()) return _uiState.value.conversations
            
            return _uiState.value.conversations.filter {
                it.customerName.lowercase().contains(query) ||
                it.customerEmail.lowercase().contains(query) ||
                it.lastMessage?.lowercase()?.contains(query) == true
            }
        }
}

