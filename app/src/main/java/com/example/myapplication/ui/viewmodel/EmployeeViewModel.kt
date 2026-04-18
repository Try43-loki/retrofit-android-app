package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.Employee
import com.example.myapplication.remote.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EmployeeViewModel : ViewModel() {
    private val _employees = MutableStateFlow<List<Employee>>(emptyList())
    val employees: StateFlow<List<Employee>> = _employees

    private val _employee = MutableStateFlow<Employee?>(null)
    val employee: StateFlow<Employee?> = _employee

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun fetchEmployees() = launchRequest {
        val response = RetrofitInstance.api.getEmployees()
        _employees.value = response
        _message.value = "Loaded ${response.size} employees"
    }

    fun fetchEmployee(id: String) = launchRequest {
        val normalizedId = id.trim()
        require(normalizedId.isNotBlank()) { "ID cannot be empty" }
        val response = RetrofitInstance.api.getEmployee(normalizedId)
        _employee.value = response
        _message.value = "Loaded employee #$normalizedId"
    }

    fun createEmployee(name: String, age: Int, phone: String) = launchRequest {
        require(name.isNotBlank()) { "Name cannot be empty" }
        require(age > 0) { "Age must be greater than 0" }
        require(phone.isNotBlank()) { "Phone cannot be empty" }

        val payload = Employee(
            name = name.trim(),
            age = age,
            phone = phone.trim()
        )
        val response = RetrofitInstance.api.createEmployee(payload)
        _employee.value = response
        _message.value = "Created employee with id: ${response.id ?: "N/A"}"
    }

    fun updateEmployee(id: String, name: String, age: Int, phone: String) = launchRequest {
        val normalizedId = id.trim()
        require(normalizedId.isNotBlank()) { "ID cannot be empty" }
        require(name.isNotBlank()) { "Name cannot be empty" }
        require(age > 0) { "Age must be greater than 0" }
        require(phone.isNotBlank()) { "Phone cannot be empty" }

        val payload = Employee(
            id = normalizedId,
            name = name.trim(),
            age = age,
            phone = phone.trim()
        )
        val response = RetrofitInstance.api.updateEmployee(normalizedId, payload)
        _employee.value = response
        _message.value = "Updated employee #$normalizedId"
    }

    fun deleteEmployee(id: String) = launchRequest {
        val normalizedId = id.trim()
        require(normalizedId.isNotBlank()) { "ID cannot be empty" }
        val response = RetrofitInstance.api.deleteEmployee(normalizedId)
        if (!response.isSuccessful) {
            throw IllegalStateException("Delete failed with code ${response.code()}")
        }
        _employee.value = null
        _employees.value = _employees.value.filterNot { it.id == normalizedId }
        _message.value = "Deleted employee #$normalizedId"
    }

    private fun launchRequest(block: suspend () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _message.value = null
            try {
                block()
            } catch (e: Exception) {
                _error.value = "Request failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
