package com.example.manekelsa.data.repository

import com.example.manekelsa.data.model.Rating
import com.example.manekelsa.utils.Constants
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class RatingRepository {
    private val db = FirebaseDatabase.getInstance().getReference("Ratings")

    suspend fun addRating(rating: Rating): Result<Unit> {
        return try {
            val ref = db.child(rating.workerUid).push()
            val ratingWithUid = rating.copy(uid = ref.key ?: "")
            ref.setValue(ratingWithUid).await()
            updateWorkerAverageRating(rating.workerUid)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getRatingsForWorker(workerUid: String): Flow<List<Rating>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val ratings = snapshot.children.mapNotNull { it.getValue(Rating::class.java) }
                trySend(ratings)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        db.child(workerUid).addValueEventListener(listener)
        awaitClose { db.child(workerUid).removeEventListener(listener) }
    }

    private suspend fun updateWorkerAverageRating(workerUid: String) {
        val snapshot = db.child(workerUid).get().await()
        val ratings = snapshot.children.mapNotNull { it.getValue(Rating::class.java) }
        if (ratings.isNotEmpty()) {
            val avg = ratings.map { it.rating }.average()
            FirebaseDatabase.getInstance().getReference(Constants.WORKER_PROFILES_PATH)
                .child(workerUid).child("averageRating").setValue(avg).await()
            FirebaseDatabase.getInstance().getReference(Constants.WORKER_PROFILES_PATH)
                .child(workerUid).child("totalRatings").setValue(ratings.size).await()
        }
    }
}
