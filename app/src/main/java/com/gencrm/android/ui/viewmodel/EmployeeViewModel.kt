package com.gencrm.android.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gencrm.android.data.model.Employee
import com.gencrm.android.data.model.CreateEmployeeRequest
import com.gencrm.android.data.model.UpdateEmployeeRequest
import com.gencrm.android.data.api.ApiConfig
import com.gencrm.android.data.repository.EmployeeRepository
import com.gencrm.android.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EmployeeUiState(
    val employees: List<Employee> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedDepartment: String = "All"
)

class EmployeeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = EmployeeRepository(application, useMock = ApiConfig.USE_MOCK_API)
    
    private val _uiState = MutableStateFlow(EmployeeUiState())
    val uiState: StateFlow<EmployeeUiState> = _uiState.asStateFlow()
    
    init {
        loadEmployees()
    }
    
    fun loadEmployees(search: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            when (val result = repository.getEmployees(search = search)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        employees = result.data.employees ?: emptyList(),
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
    
    fun createEmployee(
        accountName: String,
        department: String?,
        email: String,
        phone: String?,
        location: String?,
        website: String?,
        industry: String?
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            val request = CreateEmployeeRequest(accountName, department, email, phone, location, website, industry)
            when (val result = repository.createEmployee(request)) {
                is Result.Success -> {
                    loadEmployees(_uiState.value.searchQuery.takeIf { it.isNotEmpty() })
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
    
    fun updateEmployee(
        id: String,
        accountName: String?,
        department: String?,
        email: String?,
        phone: String?,
        location: String?,
        website: String?,
        industry: String?,
        status: String?
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            val request = UpdateEmployeeRequest(accountName, department, email, phone, location, website, industry, status)
            when (val result = repository.updateEmployee(id, request)) {
                is Result.Success -> {
                    loadEmployees(_uiState.value.searchQuery.takeIf { it.isNotEmpty() })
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
    
    fun deleteEmployee(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            when (val result = repository.deleteEmployee(id)) {
                is Result.Success -> {
                    loadEmployees(_uiState.value.searchQuery.takeIf { it.isNotEmpty() })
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
        loadEmployees(query.takeIf { it.isNotEmpty() })
    }
    
    fun updateDepartmentFilter(department: String) {
        _uiState.value = _uiState.value.copy(selectedDepartment = department)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    val filteredEmployees: List<Employee>
        get() {
            var filtered = _uiState.value.employees
            val query = _uiState.value.searchQuery.lowercase()
            
            // Apply department filter
            if (_uiState.value.selectedDepartment != "All") {
                filtered = filtered.filter { it.department == _uiState.value.selectedDepartment }
            }
            
            // Apply search filter
            if (query.isNotEmpty()) {
                filtered = filtered.filter {
                    it.accountName.lowercase().contains(query) ||
                    it.email.lowercase().contains(query) ||
                    it.department?.lowercase()?.contains(query) == true
                }
            }
            
            return filtered
        }
}

