package com.example.manekelsa.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.manekelsa.ui.components.ManeKelsaPrimaryButton
import com.example.manekelsa.ui.components.ManeKelsaTextField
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
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    
    val registrationState by workerViewModel.registrationState.collectAsState()
    val user by authViewModel.user.collectAsState()
    val context = LocalContext.current

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { photoUri = it }

    LaunchedEffect(registrationState) {
        if (registrationState is RegistrationState.Success) {
            Toast.makeText(context, "Registered successfully!", Toast.LENGTH_SHORT).show()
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
                title = { Text("Register as Worker", color = Color.White) },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Professional Details",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            
            ManeKelsaTextField(
                value = skill,
                onValueChange = { skill = it },
                label = "Skill Category (e.g. Plumber)",
                leadingIcon = Icons.Default.Work
            )
            
            ManeKelsaTextField(
                value = locality,
                onValueChange = { locality = it },
                label = "Locality",
                leadingIcon = Icons.Default.Place
            )
            
            ManeKelsaTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "Phone Number",
                leadingIcon = Icons.Default.Phone
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedButton(
                onClick = { photoLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (photoUri == null) "Select Profile Photo" else "Photo Selected ✅")
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            ManeKelsaPrimaryButton(
                text = "Register",
                onClick = { 
                    user?.let { 
                        workerViewModel.registerWorker(it.uid, it.name, skill, locality, phone, photoUri)
                    }
                },
                isLoading = registrationState is RegistrationState.Loading
            )
        }
    }
}
