package com.example.manekelsa.data.repository

import com.example.manekelsa.data.model.Review
import com.example.manekelsa.utils.Constants
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ReviewRepository {
    private val db = FirebaseDatabase.getInstance().getReference("Reviews")

    suspend fun addReview(review: Review): Result<Unit> {
        return try {
            val ref = db.child(review.workerUid).push()
            val reviewWithId = review.copy(reviewId = ref.key ?: "")
            ref.setValue(reviewWithId).await()
            updateWorkerAverageRating(review.workerUid)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getReviewsForWorker(workerUid: String): Flow<List<Review>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Review::class.java) }
                trySend(list.sortedByDescending { it.timestamp })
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
        val reviews = snapshot.children.mapNotNull { it.getValue(Review::class.java) }
        if (reviews.isNotEmpty()) {
            val avg = reviews.map { it.rating }.average()
            FirebaseDatabase.getInstance().getReference("WorkerProfiles")
                .child(workerUid).child("averageRating").setValue(avg).await()
            FirebaseDatabase.getInstance().getReference("WorkerProfiles")
                .child(workerUid).child("totalRatings").setValue(reviews.size).await()
        }
    }
}
