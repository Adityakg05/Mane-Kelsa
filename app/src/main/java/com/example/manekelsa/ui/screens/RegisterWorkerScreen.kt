package com.example.manekelsa.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.manekelsa.ui.components.GlassCard
import com.example.manekelsa.ui.components.ManeKelsaPrimaryButton
import com.example.manekelsa.ui.components.ManeKelsaTextField
import com.example.manekelsa.ui.theme.CardDark
import com.example.manekelsa.ui.theme.SurfaceDark
import com.example.manekelsa.viewmodel.AuthViewModel
import com.example.manekelsa.viewmodel.RegistrationState
import com.example.manekelsa.viewmodel.WorkerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterWorkerScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    workerViewModel: WorkerViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    var skill by remember { mutableStateOf("") }
    var locality by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var exp by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    
    val registrationState by workerViewModel.registrationState.collectAsState()
    val user by authViewModel.user.collectAsState()
    val context = LocalContext.current

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { photoUri = it }

    LaunchedEffect(registrationState) {
        if (registrationState is RegistrationState.Success) {
            Toast.makeText(context, "Welcome aboard! Registered successfully.", Toast.LENGTH_SHORT).show()
            onSuccess()
            workerViewModel.resetRegistrationState()
        } else if (registrationState is RegistrationState.Error) {
            Toast.makeText(context, (registrationState as RegistrationState.Error).message, Toast.LENGTH_SHORT).show()
            workerViewModel.resetRegistrationState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Worker Registration", fontWeight = FontWeight.Bold, color = Color.White) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Profile Photo Selection
            Box(contentAlignment = Alignment.BottomEnd) {
                Surface(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .clickable { photoLauncher.launch("image/*") },
                    color = CardDark
                ) {
                    if (photoUri != null) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(Icons.Default.AddAPhoto, null, modifier = Modifier.padding(32.dp), tint = Color.Gray)
                    }
                }
                IconButton(
                    onClick = { photoLauncher.launch("image/*") },
                    modifier = Modifier.background(MaterialTheme.colorScheme.primary, CircleShape).size(36.dp)
                ) {
                    Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            Text(
                text = "Professional Details",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            
            GlassCard(cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ManeKelsaTextField(
                        value = skill,
                        onValueChange = { skill = it },
                        label = "Skill Category (e.g. Plumber)",
                        leadingIcon = Icons.Default.Work
                    )
                    
                    ManeKelsaTextField(
                        value = locality,
                        onValueChange = { locality = it },
                        label = "Locality / Area",
                        leadingIcon = Icons.Default.Place
                    )
                    
                    ManeKelsaTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "Phone Number",
                        leadingIcon = Icons.Default.Phone
                    )

                    ManeKelsaTextField(
                        value = exp,
                        onValueChange = { exp = it },
                        label = "Years of Experience",
                        leadingIcon = Icons.Default.Timeline
                    )

                    ManeKelsaTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = "Short Bio",
                        leadingIcon = Icons.Default.Description
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            ManeKelsaPrimaryButton(
                text = "Complete Registration",
                onClick = { 
                    user?.let { 
                        workerViewModel.registerWorker(it.uid, it.name, skill, locality, phone, photoUri)
                    }
                },
                isLoading = registrationState is RegistrationState.Loading,
                enabled = skill.isNotBlank() && locality.isNotBlank() && phone.isNotBlank()
            )

            Text(
                text = "By registering, you agree to our terms of service and professional guidelines.",
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
