package com.example.manekelsa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manekelsa.data.model.Booking
import com.example.manekelsa.data.model.BookingStatus
import com.example.manekelsa.data.repository.BookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookingViewModel : ViewModel() {
    private val repository = BookingRepository()

    private val _bookingState = MutableStateFlow<BookingState>(BookingState.Idle)
    val bookingState = _bookingState.asStateFlow()

    fun requestBooking(booking: Booking) {
        _bookingState.value = BookingState.Loading
        viewModelScope.launch {
            repository.createBooking(booking)
                .onSuccess { _bookingState.value = BookingState.Success(it) }
                .onFailure { _bookingState.value = BookingState.Error(it.message ?: "Failed to book") }
        }
    }

    fun getBookingsForWorker(workerId: String) = repository.getBookingsForWorker(workerId)
    fun getBookingsForCustomer(customerId: String) = repository.getBookingsForCustomer(customerId)

    fun updateStatus(bookingId: String, status: BookingStatus) {
        viewModelScope.launch {
            repository.updateBookingStatus(bookingId, status)
        }
    }

    fun resetState() {
        _bookingState.value = BookingState.Idle
    }
}

sealed class BookingState {
    object Idle : BookingState()
    object Loading : BookingState()
    data class Success(val id: String) : BookingState()
    data class Error(val message: String) : BookingState()
}
