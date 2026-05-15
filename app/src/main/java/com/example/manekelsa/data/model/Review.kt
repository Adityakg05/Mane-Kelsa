package com.example.manekelsa.data.model

data class Review(
    val reviewId: String = "",
    val workerUid: String = "",
    val reviewerUid: String = "",
    val reviewerName: String = "",
    val rating: Int = 0,
    val comment: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
