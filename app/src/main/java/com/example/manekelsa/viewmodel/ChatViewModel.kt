package com.example.manekelsa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manekelsa.data.model.Chat
import com.example.manekelsa.data.model.Message
import com.example.manekelsa.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    private val repository = ChatRepository()

    private val _chats = MutableStateFlow<List<Chat>>(emptyList())
    val chats = _chats.asStateFlow()

    fun getChats(uid: String) {
        viewModelScope.launch {
            repository.getChatsForUser(uid).collect { _chats.value = it }
        }
    }

    fun getMessages(chatId: String) = repository.getMessages(chatId)

    fun sendMessage(chatId: String, senderUid: String, text: String) {
        viewModelScope.launch {
            val msg = Message(senderUid = senderUid, text = text)
            repository.sendMessage(chatId, msg)
        }
    }
    
    suspend fun getOrCreateChat(uid1: String, uid2: String) = repository.getOrCreateChatId(uid1, uid2)
}
