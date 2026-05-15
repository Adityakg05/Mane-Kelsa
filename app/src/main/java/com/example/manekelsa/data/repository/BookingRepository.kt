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

    suspend fun createBooking(booking: Booking): Result<String> {
        return try {
            val ref = db.push()
            val id = ref.key ?: return Result.failure(Exception("Could not generate ID"))
            val bookingWithId = booking.copy(id = id)
            ref.setValue(bookingWithId).await()
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getBookingsForWorker(workerId: String): Flow<List<Booking>> = callbackFlow {
        val query = db.orderByChild("workerId").equalTo(workerId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Booking::class.java) }
                trySend(list.sortedByDescending { it.createdAt })
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    fun getBookingsForCustomer(customerId: String): Flow<List<Booking>> = callbackFlow {
        val query = db.orderByChild("customerId").equalTo(customerId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Booking::class.java) }
                trySend(list.sortedByDescending { it.createdAt })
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
            if (status == BookingStatus.COMPLETED) {
                // Update worker stats logic would go here
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
