package com.example.manekelsa.data.repository

import com.example.manekelsa.data.model.Booking
import com.example.manekelsa.data.model.BookingStatus
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class BookingRepository {
    private val db = FirebaseDatabase.getInstance().getReference("Bookings")

    suspend fun requestBooking(booking: Booking): Result<Unit> {
        return try {
            val ref = db.push()
            val bookingWithId = booking.copy(id = ref.key ?: "")
            ref.setValue(bookingWithId).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getBookingsForWorker(workerUid: String): Flow<List<Booking>> = callbackFlow {
        val query = db.orderByChild("workerUid").equalTo(workerUid)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Booking::class.java) }
                trySend(list.sortedByDescending { it.timestamp })
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    fun getBookingsForResident(residentUid: String): Flow<List<Booking>> = callbackFlow {
        val query = db.orderByChild("residentUid").equalTo(residentUid)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Booking::class.java) }
                trySend(list.sortedByDescending { it.timestamp })
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    suspend fun updateBookingStatus(bookingId: String, status: BookingStatus): Result<Unit> {
        return try {
            db.child(bookingId).child("status").setValue(status).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
