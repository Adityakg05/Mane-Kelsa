package com.example.manekelsa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.manekelsa.data.model.Booking
import com.example.manekelsa.data.model.BookingStatus
import com.example.manekelsa.ui.theme.CardDark
import com.example.manekelsa.ui.theme.SurfaceDark
import com.example.manekelsa.viewmodel.AuthViewModel
import com.example.manekelsa.viewmodel.BookingViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingHistoryScreen(
    onBack: () -> Unit,
    authViewModel: AuthViewModel = viewModel(),
    bookingViewModel: BookingViewModel = viewModel()
) {
    val user by authViewModel.user.collectAsState()
    val bookings by if (user != null) {
        bookingViewModel.getBookingsForCustomer(user!!.uid).collectAsState(initial = emptyList())
    } else {
        remember { mutableStateOf(emptyList<Booking>()) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking History", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = SurfaceDark
    ) { paddingValues ->
        if (bookings.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.History, null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                    Text("No bookings found.", color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(bookings) { booking ->
                    HistoryItem(booking)
                }
            }
        }
    }
}

@Composable
fun HistoryItem(booking: Booking) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = booking.workerName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(text = booking.serviceType, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                }
                StatusChip(booking.status)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Scheduled for: ${booking.bookingDate} at ${booking.bookingTime}",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 13.sp
            )
            if (booking.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = booking.description, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun StatusChip(status: BookingStatus) {
    val color = when (status) {
        BookingStatus.PENDING -> Color.Yellow
        BookingStatus.ACCEPTED -> Color.Cyan
        BookingStatus.COMPLETED -> Color.Green
        BookingStatus.REJECTED, BookingStatus.CANCELLED -> Color.Red
    }
    Text(
        text = status.name,
        color = color,
        modifier = Modifier
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold
    )
}
