package com.example.manekelsa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manekelsa.data.repository.AiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AiViewModel : ViewModel() {
    private val repository = AiRepository()

    private val _aiTips = MutableStateFlow<String?>(null)
    val aiTips = _aiTips.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun fetchProfileTips(skill: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _aiTips.value = repository.getProfileTips(skill)
            _isLoading.value = false
        }
    }

    fun fetchHiringTips() {
        viewModelScope.launch {
            _isLoading.value = true
            _aiTips.value = repository.getHiringTips()
            _isLoading.value = false
        }
    }
}
