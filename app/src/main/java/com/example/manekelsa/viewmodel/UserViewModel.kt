package com.example.manekelsa.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manekelsa.data.model.User
import com.example.manekelsa.data.repository.AuthRepository
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class UserViewModel : ViewModel() {
    private val repository = AuthRepository()
    private val favoritesDb = FirebaseDatabase.getInstance().getReference("Favorites")

    private val _favorites = MutableStateFlow<List<String>>(emptyList())
    val favorites = _favorites.asStateFlow()

    fun toggleFavorite(userUid: String, workerUid: String) {
        viewModelScope.launch {
            val current = _favorites.value.toMutableList()
            if (current.contains(workerUid)) {
                current.remove(workerUid)
                favoritesDb.child(userUid).child(workerUid).removeValue().await()
            } else {
                current.add(workerUid)
                favoritesDb.child(userUid).child(workerUid).setValue(true).await()
            }
            _favorites.value = current
        }
    }

    fun loadFavorites(userUid: String) {
        viewModelScope.launch {
            val snapshot = favoritesDb.child(userUid).get().await()
            val list = snapshot.children.mapNotNull { it.key }
            _favorites.value = list
        }
    }
}
