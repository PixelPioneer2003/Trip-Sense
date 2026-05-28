package com.example.tripsense.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripsense.model.User
import com.example.tripsense.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _loginStatus = MutableLiveData<UserRole?>()
    val loginStatus: LiveData<UserRole?> = _loginStatus

    fun login(email: String, pass: String) {
        if (!validateInput(email, pass)) return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            // Simulate network delay
            delay(1000)
            
            if (email == "admin@gmail.com" && pass == "admin123") {
                _user.value = User(email, UserRole.ADMIN)
                _loginStatus.value = UserRole.ADMIN
            } else {
                _user.value = User(email, UserRole.USER)
                _loginStatus.value = UserRole.USER
            }
            
            _isLoading.value = false
        }
    }

    fun signup(email: String, pass: String) {
        if (!validateInput(email, pass)) return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            // Simulate network delay
            delay(1000)
            // Sign up defaults to USER role for simplicity in this flow
            _user.value = User(email, UserRole.USER)
            _loginStatus.value = UserRole.USER
            _isLoading.value = false
        }
    }

    private fun validateInput(email: String, pass: String): Boolean {
        if (email.isEmpty() || pass.isEmpty()) {
            _error.value = "Fields cannot be empty"
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _error.value = "Invalid email format"
            return false
        }
        if (pass.length < 6) {
            _error.value = "Password must be at least 6 characters"
            return false
        }
        return true
    }

    fun clearError() {
        _error.value = null
    }

    fun clearLoginStatus() {
        _loginStatus.value = null
    }
}