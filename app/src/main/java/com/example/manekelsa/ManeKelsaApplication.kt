package com.example.manekelsa

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase

class ManeKelsaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        // Enable offline persistence
        FirebaseDatabase.getInstance().setPersistenceEnabled(true)
    }
}
