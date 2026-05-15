package com.example.manekelsa.data.model

data class Rating(
    val uid: String = "",
    val workerUid: String = "",
    val reviewerName: String = "",
    val rating: Int = 0,
    val comment: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
