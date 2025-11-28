package com.gencrm.android.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gencrm.android.data.model.Customer
import com.gencrm.android.data.model.CreateCustomerRequest
import com.gencrm.android.data.model.UpdateCustomerRequest
import com.gencrm.android.data.api.ApiConfig
import com.gencrm.android.data.repository.CustomerRepository
import com.gencrm.android.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CustomerUiState(
    val customers: List<Customer> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = ""
)

class CustomerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CustomerRepository(application, useMock = ApiConfig.USE_MOCK_API)
    
    private val _uiState = MutableStateFlow(CustomerUiState())
    val uiState: StateFlow<CustomerUiState> = _uiState.asStateFlow()
    
    init {
        loadCustomers()
    }
    
    fun loadCustomers(search: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            when (val result = repository.getCustomers(search = search)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        customers = result.data.customers ?: emptyList(),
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
    
    fun createCustomer(
        fname: String,
        lname: String,
        email: String,
        phone: String?,
        address: String,
        city: String,
        zip: String,
        country: String,
        status: String = "active"
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val location = listOf(address, city, zip, country)
                .filter { it.isNotBlank() }
                .joinToString(", ")
                .ifEmpty { null }

            val request = CreateCustomerRequest(fname, lname, email, phone, location, status)
            when (val result = repository.createCustomer(request)) {
                is Result.Success -> {
                    loadCustomers(_uiState.value.searchQuery.takeIf { it.isNotEmpty() })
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
    
    fun updateCustomer(
        id: String,
        fname: String?,
        lname: String?,
        email: String?,
        phone: String?,
        address: String?,
        city: String?,
        zip: String?,
        country: String?,
        status: String?
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val location = listOfNotNull(
                address?.takeIf { it.isNotBlank() },
                city?.takeIf { it.isNotBlank() },
                zip?.takeIf { it.isNotBlank() },
                country?.takeIf { it.isNotBlank() }
            ).joinToString(", ").ifEmpty { null }

            val request = UpdateCustomerRequest(fname, lname, email, phone, location, status)
            when (val result = repository.updateCustomer(id, request)) {
                is Result.Success -> {
                    loadCustomers(_uiState.value.searchQuery.takeIf { it.isNotEmpty() })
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
    
    fun deleteCustomer(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            when (val result = repository.deleteCustomer(id)) {
                is Result.Success -> {
                    loadCustomers(_uiState.value.searchQuery.takeIf { it.isNotEmpty() })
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
    
    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        loadCustomers(query.takeIf { it.isNotEmpty() })
    }
    
    fun toggleStatus(customer: Customer) {
        viewModelScope.launch {
            val nextStatus = if (customer.status.equals("active", true)) "inactive" else "active"
            when (repository.updateStatus(customer._id ?: return@launch, nextStatus)) {
                is Result.Success -> loadCustomers(_uiState.value.searchQuery.takeIf { it.isNotEmpty() })
                is Result.Error -> _uiState.value = _uiState.value.copy(errorMessage = "Unable to update status")
                else -> {}
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    val filteredCustomers: List<Customer>
        get() {
            val query = _uiState.value.searchQuery.lowercase()
            if (query.isEmpty()) return _uiState.value.customers
            
            return _uiState.value.customers.filter {
                it.fullName.lowercase().contains(query) ||
                it.email?.lowercase()?.contains(query) == true ||
                it.phone?.lowercase()?.contains(query) == true
            }
        }
}

