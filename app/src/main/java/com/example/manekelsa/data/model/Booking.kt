package com.example.manekelsa.data.model

data class Booking(
    val id: String = "",
    val workerId: String = "",
    val workerName: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val serviceType: String = "",
    val description: String = "",
    val locality: String = "",
    val bookingDate: String = "",
    val bookingTime: String = "",
    val status: BookingStatus = BookingStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

enum class BookingStatus {
    PENDING, ACCEPTED, REJECTED, COMPLETED, CANCELLED
}
