package com.example.manekelsa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.manekelsa.ui.navigation.AppNavigation
import com.example.manekelsa.ui.theme.ManeKelsaTheme
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        FirebaseApp.initializeApp(this)
        
        enableEdgeToEdge()
        setContent {
            ManeKelsaTheme {
                AppNavigation()
            }
        }
    }
}
