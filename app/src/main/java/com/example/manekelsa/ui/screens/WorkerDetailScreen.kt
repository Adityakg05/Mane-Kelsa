package com.example.manekelsa.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.manekelsa.data.model.Booking
import com.example.manekelsa.ui.components.ManeKelsaPrimaryButton
import com.example.manekelsa.ui.components.ManeKelsaTextField
import com.example.manekelsa.ui.theme.*
import com.example.manekelsa.viewmodel.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDetailScreen(
    workerId: String,
    onBackClick: () -> Unit,
    onNavigateToChat: (String, String) -> Unit,
    workerViewModel: WorkerViewModel = viewModel(),
    ratingViewModel: RatingViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    bookingViewModel: BookingViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel()
) {
    val workerProfile by workerViewModel.getWorkerProfile(workerId).collectAsState(initial = null)
    val user by authViewModel.user.collectAsState()
    val ratingState by ratingViewModel.ratingState.collectAsState()
    val bookingState by bookingViewModel.bookingState.collectAsState()
    val context = LocalContext.current
    var showRatingDialog by remember { mutableStateOf(false) }
    var showBookingDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(ratingState) {
        if (ratingState is RatingState.Success) {
            Toast.makeText(context, "Rating added!", Toast.LENGTH_SHORT).show()
            showRatingDialog = false
            ratingViewModel.resetState()
        }
    }

    LaunchedEffect(bookingState) {
        if (bookingState is BookingState.Success) {
            Toast.makeText(context, "Booking requested!", Toast.LENGTH_SHORT).show()
            showBookingDialog = false
            bookingViewModel.resetState()
        }
    }

    if (showRatingDialog) {
        RatingDialog(
            onDismiss = { showRatingDialog = false },
            onSubmit = { rating, comment ->
                user?.let { ratingViewModel.addRating(workerId, it.name, rating, comment) }
            },
            isLoading = ratingState is RatingState.Loading
        )
    }

    if (showBookingDialog) {
        BookingDialog(
            onDismiss = { showBookingDialog = false },
            onSubmit = { description, date ->
                user?.let {
                    val booking = Booking(
                        residentUid = it.uid,
                        residentName = it.name,
                        workerUid = workerId,
                        workerName = workerProfile?.name ?: "",
                        serviceType = workerProfile?.skillCategory ?: "",
                        description = description,
                        bookingDate = date
                    )
                    bookingViewModel.requestBooking(booking)
                }
            },
            isLoading = bookingState is BookingState.Loading
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Worker Profile", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        user?.let { me ->
                            scope.launch {
                                val chatId = chatViewModel.getOrCreateChat(me.uid, workerId)
                                onNavigateToChat(chatId, workerProfile?.name ?: "Worker")
                            }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chat", tint = Color.White)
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
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (profile.photoUrl.isNotEmpty()) {
                    AsyncImage(
                        model = profile.photoUrl,
                        contentDescription = null,
                        modifier = Modifier.size(120.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Surface(modifier = Modifier.size(120.dp), shape = CircleShape, color = CardDark) {
                        Icon(Icons.Default.Person, null, modifier = Modifier.padding(32.dp), tint = Color.Gray)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(text = profile.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(text = profile.skillCategory, color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showRatingDialog = true }
                ) {
                    Icon(Icons.Default.Star, null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                    Text(text = " ${String.format("%.1f", profile.averageRating)} (${profile.totalRatings} reviews)", color = Color.White)
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "About", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(text = profile.bio.ifEmpty { "No bio provided." }, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Location", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(text = profile.locality, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Contact", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(text = profile.phoneNumber, color = Color.White.copy(alpha = 0.7f))
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                ManeKelsaPrimaryButton(
                    text = "Request Booking",
                    onClick = { showBookingDialog = true },
                    enabled = profile.availability
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:${profile.phoneNumber}")
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Call, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Call ${profile.name}")
                }
                
                if (profile.availability) {
                    Text(
                        text = "Currently Available",
                        color = SuccessGreen,
                        modifier = Modifier.padding(top = 16.dp),
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "Currently Busy",
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 16.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AccentPurple)
        }
    }
}

@Composable
fun BookingDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, Long) -> Unit,
    isLoading: Boolean
) {
    var description by remember { mutableStateOf("") }
    // In real app, use DatePicker
    val date = System.currentTimeMillis() + 86400000 // Mock: Tomorrow

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Booking", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                ManeKelsaTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Work Description"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Requested Date: Tomorrow (Mock)", color = Color.Gray, fontSize = 12.sp)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(description, date) },
                enabled = !isLoading && description.isNotBlank()
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun RatingDialog(
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit,
    isLoading: Boolean
) {
    var rating by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rate Worker", fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row {
                    for (i in 1..5) {
                        Icon(
                            imageVector = if (i <= rating) Icons.Default.Star else Icons.Outlined.Star,
                            contentDescription = null,
                            tint = if (i <= rating) GoldAccent else Color.Gray,
                            modifier = Modifier
                                .size(40.dp)
                                .clickable { rating = i }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                ManeKelsaTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = "Your feedback (Optional)"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(rating, comment) },
                enabled = !isLoading && rating > 0
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancel")
            }
        }
    )
}
