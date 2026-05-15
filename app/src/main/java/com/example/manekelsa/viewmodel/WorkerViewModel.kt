package com.example.manekelsa.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manekelsa.data.model.AvailabilityStatus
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

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState = _updateState.asStateFlow()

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

    fun updateAvailability(uid: String, status: AvailabilityStatus) {
        viewModelScope.launch {
            repository.updateAvailabilityStatus(uid, status)
        }
    }

    fun updateProfile(worker: WorkerProfile, photoUri: Uri?) {
        _updateState.value = UpdateState.Loading
        viewModelScope.launch {
            try {
                var finalPhotoUrl = worker.photoUrl
                if (photoUri != null) {
                    val uploadResult = storageRepository.uploadProfileImage(worker.uid, photoUri)
                    if (uploadResult.isSuccess) {
                        finalPhotoUrl = uploadResult.getOrNull() ?: worker.photoUrl
                    }
                }
                
                val updatedWorker = worker.copy(photoUrl = finalPhotoUrl)
                repository.updateWorkerProfile(updatedWorker)
                    .onSuccess { _updateState.value = UpdateState.Success }
                    .onFailure { _updateState.value = UpdateState.Error(it.message ?: "Update failed") }
            } catch (e: Exception) {
                _updateState.value = UpdateState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun resetRegistrationState() {
        _registrationState.value = RegistrationState.Idle
    }
    
    fun resetUpdateState() {
        _updateState.value = UpdateState.Idle
    }
}

sealed class RegistrationState {
    object Idle : RegistrationState()
    object Loading : RegistrationState()
    object Success : RegistrationState()
    data class Error(val message: String) : RegistrationState()
}

sealed class UpdateState {
    object Idle : UpdateState()
    object Loading : UpdateState()
    object Success : UpdateState()
    data class Error(val message: String) : UpdateState()
}
