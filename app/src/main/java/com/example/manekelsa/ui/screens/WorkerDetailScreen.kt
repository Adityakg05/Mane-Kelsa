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
import androidx.compose.material.icons.filled.*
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
import com.example.manekelsa.data.model.AvailabilityStatus
import com.example.manekelsa.data.model.Booking
import com.example.manekelsa.data.model.Review
import com.example.manekelsa.ui.components.GlassCard
import com.example.manekelsa.ui.components.ManeKelsaPrimaryButton
import com.example.manekelsa.ui.components.ManeKelsaTextField
import com.example.manekelsa.ui.components.StatusBadge
import com.example.manekelsa.ui.theme.*
import com.example.manekelsa.viewmodel.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDetailScreen(
    workerId: String,
    onBackClick: () -> Unit,
    onNavigateToChat: (String, String) -> Unit,
    workerViewModel: WorkerViewModel = viewModel(),
    ratingViewModel: ReviewViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    bookingViewModel: BookingViewModel = viewModel(),
    chatViewModel: ChatViewModel = viewModel(),
    aiViewModel: AiViewModel = viewModel()
) {
    val workerProfile by workerViewModel.getWorkerProfile(workerId).collectAsState(initial = null)
    val user by authViewModel.user.collectAsState()
    val reviewState by ratingViewModel.reviewState.collectAsState()
    val bookingState by bookingViewModel.bookingState.collectAsState()
    val reviews by ratingViewModel.getReviews(workerId).collectAsState(initial = emptyList())
    val aiTips by aiViewModel.aiTips.collectAsState()
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showRatingDialog by remember { mutableStateOf(false) }
    var showBookingDialog by remember { mutableStateOf(false) }

    LaunchedEffect(workerProfile) {
        workerProfile?.let { aiViewModel.fetchProfileTips(it.skillCategory) }
    }

    LaunchedEffect(reviewState) {
        if (reviewState is ReviewState.Success) {
            Toast.makeText(context, "Review added!", Toast.LENGTH_SHORT).show()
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
        AdvancedRatingDialog(
            onDismiss = { showRatingDialog = false },
            onSubmit = { rating, comment ->
                user?.let { ratingViewModel.addReview(workerId, it.uid, it.name, rating, comment) }
            },
            isLoading = reviewState is ReviewState.Loading
        )
    }

    if (showBookingDialog) {
        AdvancedBookingDialog(
            onDismiss = { showBookingDialog = false },
            onSubmit = { description, date, time ->
                user?.let {
                    val booking = Booking(
                        customerId = it.uid,
                        customerName = it.name,
                        workerId = workerId,
                        workerName = workerProfile?.name ?: "",
                        serviceType = workerProfile?.skillCategory ?: "",
                        description = description,
                        bookingDate = date,
                        bookingTime = time,
                        locality = workerProfile?.locality ?: ""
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
                title = { Text("Profile Details", fontWeight = FontWeight.Bold, color = Color.White) },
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
                    .padding(24.dp)
            ) {
                // Large Profile Photo with Glass Frame
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    GlassCard(cornerRadius = 100.dp, borderWidth = 2.dp) {
                        if (profile.photoUrl.isNotEmpty()) {
                            AsyncImage(
                                model = profile.photoUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Surface(modifier = Modifier.size(160.dp), shape = CircleShape, color = CardDark) {
                                Icon(Icons.Default.Person, null, modifier = Modifier.padding(40.dp), tint = Color.Gray)
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(text = profile.name, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                    Text(text = profile.skillCategory, color = MaterialTheme.colorScheme.primary, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(8.dp))
                    StatusBadge(profile.availabilityStatus)
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    DetailStatItem("Rating", String.format("%.1f", profile.averageRating), Icons.Default.Star, GoldAccent)
                    DetailStatItem("Exp", "${profile.experienceYears}Y", Icons.Default.Work, Color.Cyan)
                    DetailStatItem("Jobs", profile.completedJobs.toString(), Icons.Default.CheckCircle, SuccessGreen)
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // About Section
                Text(text = "About", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                GlassCard(cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = profile.bio.ifEmpty { "No bio provided." },
                            color = Color.White.copy(alpha = 0.7f),
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Location", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = profile.locality, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                            }
                            if (profile.latitude != 0.0) {
                                IconButton(onClick = {
                                    val uri = "geo:${profile.latitude},${profile.longitude}?q=${profile.latitude},${profile.longitude}(${profile.name})"
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                                    context.startActivity(intent)
                                }) {
                                    Icon(Icons.Default.Map, null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "Contact", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = profile.phoneNumber, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))

                // AI Tips Section
                aiTips?.let { tips ->
                    Text(text = "Smart Hiring Tips", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    GlassCard(cornerRadius = 24.dp) {
                        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.AutoAwesome, null, tint = GoldAccent, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(text = tips, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
                
                // Action Buttons
                ManeKelsaPrimaryButton(
                    text = "Request Booking",
                    onClick = { showBookingDialog = true },
                    enabled = profile.availabilityStatus == AvailabilityStatus.AVAILABLE
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:${profile.phoneNumber}")
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                ) {
                    Icon(Icons.Default.Call, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Call ${profile.name}", color = Color.White)
                }
                
                Spacer(modifier = Modifier.height(32.dp))

                // Reviews Section
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Reviews", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { showRatingDialog = true }) {
                        Text("Add Review", color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                
                if (reviews.isEmpty()) {
                    Text("No reviews yet.", color = Color.Gray, modifier = Modifier.padding(bottom = 24.dp))
                } else {
                    reviews.forEach { review ->
                        AdvancedReviewCard(review)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AccentPurple)
        }
    }
}

@Composable
fun DetailStatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = value, color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
        Text(text = label, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
    }
}

@Composable
fun AdvancedReviewCard(review: Review) {
    GlassCard(cornerRadius = 20.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = review.reviewerName, color = Color.White, fontWeight = FontWeight.Bold)
                Row {
                    repeat(5) { i ->
                        Icon(
                            imageVector = if (i < review.rating) Icons.Default.Star else Icons.Outlined.Star,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = review.comment, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(review.timestamp)),
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun AdvancedRatingDialog(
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
                enabled = !isLoading && rating > 0,
                colors = ButtonDefaults.buttonColors(containerColor = AccentPurple)
            ) {
                Text("Submit Review")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AdvancedBookingDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit,
    isLoading: Boolean
) {
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Booking", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ManeKelsaTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = "Date (e.g. 24th Oct)"
                )
                ManeKelsaTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = "Time (e.g. 10:00 AM)"
                )
                ManeKelsaTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Service Description"
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(description, date, time) },
                enabled = !isLoading && description.isNotBlank() && date.isNotBlank() && time.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
            ) {
                Text("Confirm Request")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
