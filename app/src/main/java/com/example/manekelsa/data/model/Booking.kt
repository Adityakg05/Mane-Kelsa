package com.example.manekelsa.data.model

data class Booking(
    val id: String = "",
    val residentUid: String = "",
    val residentName: String = "",
    val workerUid: String = "",
    val workerName: String = "",
    val serviceType: String = "",
    val description: String = "",
    val bookingDate: Long = 0L,
    val status: BookingStatus = BookingStatus.PENDING,
    val timestamp: Long = System.currentTimeMillis()
)

enum class BookingStatus {
    PENDING, ACCEPTED, REJECTED, COMPLETED, CANCELLED
}
