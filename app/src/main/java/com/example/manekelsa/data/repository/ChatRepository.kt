package com.example.manekelsa.data.repository

import com.example.manekelsa.data.model.Chat
import com.example.manekelsa.data.model.Message
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ChatRepository {
    private val db = FirebaseDatabase.getInstance().getReference("Chats")
    private val msgDb = FirebaseDatabase.getInstance().getReference("Messages")

    suspend fun sendMessage(chatId: String, message: Message): Result<Unit> {
        return try {
            val ref = msgDb.child(chatId).push()
            val msgWithId = message.copy(messageId = ref.key ?: "")
            ref.setValue(msgWithId).await()
            db.child(chatId).child("lastMessage").setValue(message.text).await()
            db.child(chatId).child("lastTimestamp").setValue(message.timestamp).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Message::class.java) }
                trySend(list)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        msgDb.child(chatId).addValueEventListener(listener)
        awaitClose { msgDb.child(chatId).removeEventListener(listener) }
    }

    fun getChatsForUser(uid: String): Flow<List<Chat>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Chat::class.java) }
                    .filter { it.participantUids.contains(uid) }
                trySend(list.sortedByDescending { it.lastTimestamp })
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        db.addValueEventListener(listener)
        awaitClose { db.removeEventListener(listener) }
    }
    
    suspend fun getOrCreateChatId(uid1: String, uid2: String): String {
        val chatId = if (uid1 < uid2) "${uid1}_${uid2}" else "${uid2}_$uid1"
        val snapshot = db.child(chatId).get().await()
        if (!snapshot.exists()) {
            val chat = Chat(chatId = chatId, participantUids = listOf(uid1, uid2))
            db.child(chatId).setValue(chat).await()
        }
        return chatId
    }
}
