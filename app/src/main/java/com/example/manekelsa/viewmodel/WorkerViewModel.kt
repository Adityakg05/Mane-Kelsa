package com.example.manekelsa.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manekelsa.data.model.WorkerProfile
import com.example.manekelsa.data.repository.StorageRepository
import com.example.manekelsa.data.repository.WorkerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorkerViewModel : ViewModel() {
    private val repository = WorkerRepository()
    private val storageRepository = StorageRepository()

    val allWorkers: StateFlow<List<WorkerProfile>> = repository.getAllWorkers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _registrationState = MutableStateFlow<RegistrationState>(RegistrationState.Idle)
    val registrationState = _registrationState.asStateFlow()

    fun registerWorker(uid: String, name: String, skill: String, locality: String, phone: String, photoUri: Uri?) {
        _registrationState.value = RegistrationState.Loading
        viewModelScope.launch {
            try {
                var photoUrl = ""
                if (photoUri != null) {
                    val uploadResult = storageRepository.uploadProfileImage(uid, photoUri)
                    if (uploadResult.isSuccess) {
                        photoUrl = uploadResult.getOrNull() ?: ""
                    }
                }
                
                val worker = WorkerProfile(
                    uid = uid,
                    name = name,
                    skillCategory = skill,
                    locality = locality,
                    phoneNumber = phone,
                    photoUrl = photoUrl
                )
                
                repository.registerWorker(worker)
                    .onSuccess { _registrationState.value = RegistrationState.Success }
                    .onFailure { _registrationState.value = RegistrationState.Error(it.message ?: "Failed to register") }
            } catch (e: Exception) {
                _registrationState.value = RegistrationState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun getWorkerProfile(uid: String): StateFlow<WorkerProfile?> = repository.getWorkerProfile(uid)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun toggleAvailability(uid: String, available: Boolean) {
        viewModelScope.launch {
            repository.toggleAvailability(uid, available)
        }
    }

    fun resetRegistrationState() {
        _registrationState.value = RegistrationState.Idle
    }
}

sealed class RegistrationState {
    object Idle : RegistrationState()
    object Loading : RegistrationState()
    object Success : RegistrationState()
    data class Error(val message: String) : RegistrationState()
}
