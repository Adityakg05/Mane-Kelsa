package com.example.manekelsa.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val profileImageUrl: String = "",
    val isWorker: Boolean = false
)
