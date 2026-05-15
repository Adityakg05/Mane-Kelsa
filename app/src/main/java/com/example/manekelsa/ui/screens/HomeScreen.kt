package com.example.manekelsa.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.manekelsa.ui.components.GlassCard
import com.example.manekelsa.ui.theme.*
import com.example.manekelsa.viewmodel.AuthViewModel
import com.example.manekelsa.viewmodel.WorkerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToFind: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToChats: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = viewModel(),
    workerViewModel: WorkerViewModel = viewModel()
) {
    val user by authViewModel.user.collectAsState()
    val workers by workerViewModel.allWorkers.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text("Mane Kelsa", fontWeight = FontWeight.Black, color = Color.White) 
                },
                actions = {
                    IconButton(onClick = onNavigateToChats) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chats", tint = Color.White)
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = Color.White)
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
                .verticalScroll(scrollState)
                .padding(24.dp)
        ) {
            // Header
            Text(
                text = "Hello, ${user?.name ?: "Guest"}",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Find the best help for your home",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Main Quick Action
            HomeMainCard(
                title = "Search Workers",
                subtitle = "Plumbers, Electricians & more",
                icon = Icons.Default.Search,
                onClick = onNavigateToFind
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Grid Actions
            Row(modifier = Modifier.fillMaxWidth()) {
                GridActionCard(
                    title = "Dashboard",
                    icon = Icons.Default.Dashboard,
                    color = AccentPurple,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToDashboard
                )
                Spacer(modifier = Modifier.width(16.dp))
                GridActionCard(
                    title = "Register",
                    icon = Icons.Default.PersonAdd,
                    color = SuccessGreen,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToRegister
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                GridActionCard(
                    title = "Favorites",
                    icon = Icons.Default.Favorite,
                    color = Color.Red,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToFavorites
                )
                Spacer(modifier = Modifier.width(16.dp))
                GridActionCard(
                    title = "History",
                    icon = Icons.Default.History,
                    color = GoldAccent,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToHistory
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Nearby / Featured Workers Section
            Text(
                text = "Nearby Experts",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            if (workers.isEmpty()) {
                Text("No workers available nearby.", color = Color.Gray)
            } else {
                workers.take(5).forEach { worker ->
                    FeaturedWorkerCard(worker.name, worker.skillCategory, worker.averageRating, onNavigateToFind)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HomeMainCard(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(AccentGradient))
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.CenterStart)) {
                Text(text = title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                Text(text = subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.3f),
                modifier = Modifier
                    .size(90.dp)
                    .align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
fun GridActionCard(title: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    GlassCard(
        modifier = modifier
            .height(120.dp)
            .clickable(onClick = onClick),
        cornerRadius = 24.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun FeaturedWorkerCard(name: String, skill: String, rating: Double, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 20.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = AccentPurple.copy(alpha = 0.2f)
            ) {
                Icon(Icons.Default.Person, null, modifier = Modifier.padding(12.dp), tint = AccentPurple)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, color = Color.White, fontWeight = FontWeight.Bold)
                Text(skill, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                Text(text = " $rating", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
