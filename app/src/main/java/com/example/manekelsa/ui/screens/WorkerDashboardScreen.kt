package com.example.manekelsa.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.manekelsa.data.model.AvailabilityStatus
import com.example.manekelsa.data.model.Booking
import com.example.manekelsa.data.model.BookingStatus
import com.example.manekelsa.ui.components.GlassCard
import com.example.manekelsa.ui.theme.*
import com.example.manekelsa.viewmodel.AuthViewModel
import com.example.manekelsa.viewmodel.BookingViewModel
import com.example.manekelsa.viewmodel.WorkerViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDashboardScreen(
    onBack: () -> Unit,
    onSettings: () -> Unit,
    workerViewModel: WorkerViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    bookingViewModel: BookingViewModel = viewModel()
) {
    val user by authViewModel.user.collectAsState()
    val workerProfile by if (user != null) {
        workerViewModel.getWorkerProfile(user!!.uid).collectAsState(initial = null)
    } else {
        remember { mutableStateOf(null) }
    }
    
    val bookings by if (user != null) {
        bookingViewModel.getBookingsForWorker(user!!.uid).collectAsState(initial = emptyList())
    } else {
        remember { mutableStateOf(emptyList<Booking>()) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Worker Dashboard", fontWeight = FontWeight.Black, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = SurfaceDark
    ) { paddingValues ->
        workerProfile?.let { profile ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // Profile Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (profile.photoUrl.isNotEmpty()) {
                        AsyncImage(
                            model = profile.photoUrl,
                            contentDescription = null,
                            modifier = Modifier.size(90.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Surface(modifier = Modifier.size(90.dp), shape = CircleShape, color = CardDark) {
                            Icon(Icons.Default.Person, null, modifier = Modifier.padding(24.dp), tint = Color.Gray)
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(20.dp))
                    
                    Column {
                        Text(text = profile.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        Text(text = profile.skillCategory, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                        Text(text = profile.locality, color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))

                // Stats Section
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatCard("Completed", profile.completedJobs.toString(), Icons.Default.DoneAll)
                    StatCard("Rating", String.format("%.1f", profile.averageRating), Icons.Default.Star)
                    StatCard("Earnings", "₹${profile.earnings.toInt()}", Icons.Default.Payments)
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Availability Toggle
                AvailabilitySelector(
                    currentStatus = profile.availabilityStatus,
                    onStatusChange = { workerViewModel.updateAvailability(profile.uid, it) }
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Booking Requests
                Text(text = "Recent Booking Requests", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                
                if (bookings.isEmpty()) {
                    Text(text = "No pending requests found.", color = Color.Gray)
                } else {
                    bookings.forEach { booking ->
                        AdvancedBookingCard(
                            booking = booking,
                            onAccept = { bookingViewModel.updateStatus(booking.id, BookingStatus.ACCEPTED) },
                            onReject = { bookingViewModel.updateStatus(booking.id, BookingStatus.REJECTED) },
                            onComplete = { bookingViewModel.updateStatus(booking.id, BookingStatus.COMPLETED) }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AccentPurple)
        }
    }
}

@Composable
fun AvailabilitySelector(currentStatus: AvailabilityStatus, onStatusChange: (AvailabilityStatus) -> Unit) {
    GlassCard(cornerRadius = 28.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvailabilityItem(
                status = AvailabilityStatus.AVAILABLE,
                isSelected = currentStatus == AvailabilityStatus.AVAILABLE,
                onClick = { onStatusChange(AvailabilityStatus.AVAILABLE) }
            )
            AvailabilityItem(
                status = AvailabilityStatus.BUSY,
                isSelected = currentStatus == AvailabilityStatus.BUSY,
                onClick = { onStatusChange(AvailabilityStatus.BUSY) }
            )
            AvailabilityItem(
                status = AvailabilityStatus.OFFLINE,
                isSelected = currentStatus == AvailabilityStatus.OFFLINE,
                onClick = { onStatusChange(AvailabilityStatus.OFFLINE) }
            )
        }
    }
}

@Composable
fun AvailabilityItem(status: AvailabilityStatus, isSelected: Boolean, onClick: () -> Unit) {
    val color = when (status) {
        AvailabilityStatus.AVAILABLE -> SuccessGreen
        AvailabilityStatus.BUSY -> Color.Yellow
        AvailabilityStatus.OFFLINE -> Color.Gray
    }
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .background(if (isSelected) color.copy(alpha = 0.1f) else Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(if (isSelected) color else color.copy(alpha = 0.3f), CircleShape)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = status.name,
            color = if (isSelected) color else Color.White.copy(alpha = 0.4f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    GlassCard(cornerRadius = 24.dp, modifier = Modifier.width(100.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = AccentPurple, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
            Text(text = label, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
        }
    }
}

@Composable
fun AdvancedBookingCard(booking: Booking, onAccept: () -> Unit, onReject: () -> Unit, onComplete: () -> Unit) {
    GlassCard(cornerRadius = 24.dp) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = booking.customerName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(text = booking.serviceType, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                }
                BookingStatusBadge(booking.status)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarToday, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "${booking.bookingDate} at ${booking.bookingTime}", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Place, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = booking.locality, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            }

            if (booking.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = booking.description, color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))

            when (booking.status) {
                BookingStatus.PENDING -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onAccept,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Accept")
                        }
                        OutlinedButton(
                            onClick = onReject,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ErrorRed)
                        ) {
                            Text("Reject", color = ErrorRed)
                        }
                    }
                }
                BookingStatus.ACCEPTED -> {
                    Button(
                        onClick = onComplete,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentPurple),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Mark Completed")
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
fun BookingStatusBadge(status: BookingStatus) {
    val color = when (status) {
        BookingStatus.PENDING -> Color.Yellow
        BookingStatus.ACCEPTED -> Color.Cyan
        BookingStatus.COMPLETED -> SuccessGreen
        BookingStatus.REJECTED, BookingStatus.CANCELLED -> ErrorRed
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
