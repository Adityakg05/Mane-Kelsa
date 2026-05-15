package com.example.manekelsa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manekelsa.data.model.Rating
import com.example.manekelsa.data.repository.RatingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RatingViewModel : ViewModel() {
    private val repository = RatingRepository()

    private val _ratingState = MutableStateFlow<RatingState>(RatingState.Idle)
    val ratingState = _ratingState.asStateFlow()

    fun addRating(workerUid: String, reviewerName: String, ratingValue: Int, comment: String) {
        _ratingState.value = RatingState.Loading
        viewModelScope.launch {
            val rating = Rating(
                workerUid = workerUid,
                reviewerName = reviewerName,
                rating = ratingValue,
                comment = comment
            )
            repository.addRating(rating)
                .onSuccess { _ratingState.value = RatingState.Success }
                .onFailure { _ratingState.value = RatingState.Error(it.message ?: "Failed to add rating") }
        }
    }

    fun getRatings(workerUid: String) = repository.getRatingsForWorker(workerUid)

    fun resetState() {
        _ratingState.value = RatingState.Idle
    }
}

sealed class RatingState {
    object Idle : RatingState()
    object Loading : RatingState()
    object Success : RatingState()
    data class Error(val message: String) : RatingState()
}
