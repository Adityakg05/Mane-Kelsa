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
import com.example.manekelsa.data.model.WorkerProfile
import com.example.manekelsa.ui.components.GlassCard
import com.example.manekelsa.ui.components.ManeKelsaPrimaryButton
import com.example.manekelsa.ui.components.ManeKelsaTextField
import com.example.manekelsa.ui.theme.CardDark
import com.example.manekelsa.ui.theme.SurfaceDark
import com.example.manekelsa.viewmodel.AuthViewModel
import com.example.manekelsa.viewmodel.UpdateState
import com.example.manekelsa.viewmodel.WorkerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = viewModel(),
    workerViewModel: WorkerViewModel = viewModel()
) {
    val user by authViewModel.user.collectAsState()
    val workerProfile by if (user != null) {
        workerViewModel.getWorkerProfile(user!!.uid).collectAsState(initial = null)
    } else {
        remember { mutableStateOf(null) }
    }
    
    val updateState by workerViewModel.updateState.collectAsState()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var skill by remember { mutableStateOf("") }
    var locality by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(workerProfile) {
        workerProfile?.let {
            name = it.name
            skill = it.skillCategory
            locality = it.locality
            phone = it.phoneNumber
            bio = it.bio
        }
    }

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { photoUri = it }

    LaunchedEffect(updateState) {
        if (updateState is UpdateState.Success) {
            Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
            workerViewModel.resetUpdateState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold, color = Color.White) },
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Edit Section
            Box(contentAlignment = Alignment.BottomEnd) {
                Surface(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape),
                    color = CardDark
                ) {
                    if (photoUri != null) {
                        AsyncImage(model = photoUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else if (workerProfile?.photoUrl?.isNotEmpty() == true) {
                        AsyncImage(model = workerProfile?.photoUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        Icon(Icons.Default.Person, null, modifier = Modifier.padding(24.dp), tint = Color.Gray)
                    }
                }
                IconButton(
                    onClick = { photoLauncher.launch("image/*") },
                    modifier = Modifier.background(MaterialTheme.colorScheme.primary, CircleShape).size(32.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Edit Professional Profile", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            GlassCard(cornerRadius = 24.dp) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    ManeKelsaTextField(value = name, onValueChange = { name = it }, label = "Full Name", leadingIcon = Icons.Default.Person)
                    ManeKelsaTextField(value = skill, onValueChange = { skill = it }, label = "Skill", leadingIcon = Icons.Default.Work)
                    ManeKelsaTextField(value = locality, onValueChange = { locality = it }, label = "Locality", leadingIcon = Icons.Default.Place)
                    ManeKelsaTextField(value = phone, onValueChange = { phone = it }, label = "Phone", leadingIcon = Icons.Default.Phone)
                    ManeKelsaTextField(value = bio, onValueChange = { bio = it }, label = "Bio", leadingIcon = Icons.Default.Description)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            ManeKelsaPrimaryButton(
                text = "Save Changes",
                onClick = {
                    workerProfile?.let {
                        val updated = it.copy(name = name, skillCategory = skill, locality = locality, phoneNumber = phone, bio = bio)
                        workerViewModel.updateProfile(updated, photoUri)
                    }
                },
                isLoading = updateState is UpdateState.Loading
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Logout Section
            Button(
                onClick = {
                    authViewModel.logout()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.1f), contentColor = Color.Red),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Logout, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout from Account")
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
