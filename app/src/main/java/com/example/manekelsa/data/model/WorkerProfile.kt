package com.example.manekelsa.data.model

data class WorkerProfile(
    val uid: String = "",
    val name: String = "",
    val skillCategory: String = "",
    val locality: String = "",
    val phoneNumber: String = "",
    val availabilityStatus: AvailabilityStatus = AvailabilityStatus.AVAILABLE,
    val averageRating: Double = 0.0,
    val totalRatings: Int = 0,
    val photoUrl: String = "",
    val bio: String = "",
    val experienceYears: Int = 0,
    val completedJobs: Int = 0,
    val totalBookings: Int = 0,
    val earnings: Double = 0.0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val lastUpdated: Long = System.currentTimeMillis()
)

enum class AvailabilityStatus {
    AVAILABLE, BUSY, OFFLINE
}
