package com.example.manekelsa.data.repository

import com.example.manekelsa.data.model.AvailabilityStatus
import com.example.manekelsa.data.model.WorkerProfile
import com.example.manekelsa.utils.Constants
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class WorkerRepository {
    private val db = FirebaseDatabase.getInstance().getReference(Constants.WORKER_PROFILES_PATH)

    suspend fun registerWorker(worker: WorkerProfile): Result<Unit> {
        return try {
            db.child(worker.uid).setValue(worker).await()
            FirebaseDatabase.getInstance().getReference(Constants.USERS_PATH).child(worker.uid).child("isWorker").setValue(true).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllWorkers(): Flow<List<WorkerProfile>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val workers = snapshot.children.mapNotNull { it.getValue(WorkerProfile::class.java) }
                trySend(workers)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        db.addValueEventListener(listener)
        awaitClose { db.removeEventListener(listener) }
    }

    fun getWorkerProfile(uid: String): Flow<WorkerProfile?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.getValue(WorkerProfile::class.java))
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        db.child(uid).addValueEventListener(listener)
        awaitClose { db.child(uid).removeEventListener(listener) }
    }

    suspend fun updateAvailabilityStatus(uid: String, status: AvailabilityStatus): Result<Unit> {
        return try {
            db.child(uid).child("availabilityStatus").setValue(status).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateWorkerProfile(worker: WorkerProfile): Result<Unit> {
        return try {
            db.child(worker.uid).setValue(worker).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
