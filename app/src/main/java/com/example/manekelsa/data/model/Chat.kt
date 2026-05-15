package com.example.manekelsa.data.model

data class Chat(
    val chatId: String = "",
    val participantUids: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastTimestamp: Long = System.currentTimeMillis()
)

data class Message(
    val messageId: String = "",
    val senderUid: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isSeen: Boolean = false
)
