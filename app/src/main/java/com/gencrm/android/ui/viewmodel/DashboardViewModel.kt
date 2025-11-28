package com.gencrm.android.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gencrm.android.data.repository.ConversationRepository
import com.gencrm.android.data.repository.CustomerRepository
import com.gencrm.android.data.repository.EmployeeRepository
import com.gencrm.android.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardUiState(
    val clientsCount: Int = 0,
    val accountsCount: Int = 0,
    val ticketRaisedCount: Int = 0,
    val issueSolvedCount: Int = 0,
    val dealPendingCount: Int = 0,
    val taskCount: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val customerRepository = CustomerRepository(application)
    private val employeeRepository = EmployeeRepository(application)
    private val conversationRepository = ConversationRepository(application)

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        refreshStats()
    }

    fun refreshStats() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val clients = when (val result = customerRepository.getCustomers()) {
                is Result.Success -> result.data.customers.orEmpty()
                else -> emptyList()
            }

            val accounts = when (val result = employeeRepository.getEmployees()) {
                is Result.Success -> result.data.employees.orEmpty()
                else -> emptyList()
            }

            val conversations = when (val result = conversationRepository.getConversations()) {
                is Result.Success -> result.data.conversations.orEmpty()
                else -> emptyList()
            }

            val ticketCount = conversations.size
            val resolved = conversations.count { it.status.equals("Resolved", true) }
            val pendingDeals = (accounts.size / 2) + 3 // mock metric
            val tasks = clients.size + 4 // mock metric

            _uiState.value = DashboardUiState(
                clientsCount = clients.size,
                accountsCount = accounts.size,
                ticketRaisedCount = ticketCount,
                issueSolvedCount = resolved,
                dealPendingCount = pendingDeals,
                taskCount = tasks,
                isLoading = false
            )
        }
    }
}

