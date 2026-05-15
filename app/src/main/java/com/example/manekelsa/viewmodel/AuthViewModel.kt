package com.example.manekelsa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manekelsa.data.model.User
import com.example.manekelsa.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    private val repository = AuthRepository()

    private val _user = MutableStateFlow<User?>(null)
    val user = _user.asStateFlow()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        repository.currentUser?.let { firebaseUser ->
            viewModelScope.launch {
                val details = repository.getUserDetails(firebaseUser.uid)
                _user.value = details ?: User(uid = firebaseUser.uid, email = firebaseUser.email ?: "")
            }
        }
    }

    fun login(email: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            repository.login(email, password)
                .onSuccess {
                    checkSession()
                    _authState.value = AuthState.Success
                }
                .onFailure {
                    _authState.value = AuthState.Error(it.message ?: "Login failed")
                }
        }
    }

    fun signUp(name: String, email: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            repository.signUp(name, email, password)
                .onSuccess {
                    checkSession()
                    _authState.value = AuthState.Success
                }
                .onFailure {
                    _authState.value = AuthState.Error(it.message ?: "Signup failed")
                }
        }
    }

    fun logout() {
        repository.logout()
        _user.value = null
        _authState.value = AuthState.Idle
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}
