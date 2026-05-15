package com.example.manekelsa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manekelsa.data.model.Review
import com.example.manekelsa.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReviewViewModel : ViewModel() {
    private val repository = ReviewRepository()

    private val _reviewState = MutableStateFlow<ReviewState>(ReviewState.Idle)
    val reviewState = _reviewState.asStateFlow()

    fun addReview(workerUid: String, reviewerUid: String, reviewerName: String, rating: Int, comment: String) {
        _reviewState.value = ReviewState.Loading
        viewModelScope.launch {
            val review = Review(
                workerUid = workerUid,
                reviewerUid = reviewerUid,
                reviewerName = reviewerName,
                rating = rating,
                comment = comment
            )
            repository.addReview(review)
                .onSuccess { _reviewState.value = ReviewState.Success }
                .onFailure { _reviewState.value = ReviewState.Error(it.message ?: "Failed to add review") }
        }
    }

    fun getReviews(workerUid: String) = repository.getReviewsForWorker(workerUid)

    fun resetState() {
        _reviewState.value = ReviewState.Idle
    }
}

sealed class ReviewState {
    object Idle : ReviewState()
    object Loading : ReviewState()
    object Success : ReviewState()
    data class Error(val message: String) : ReviewState()
}
