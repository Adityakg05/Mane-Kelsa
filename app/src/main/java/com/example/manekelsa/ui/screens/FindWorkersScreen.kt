package com.example.manekelsa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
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
import com.example.manekelsa.data.model.WorkerProfile
import com.example.manekelsa.ui.components.ManeKelsaTextField
import com.example.manekelsa.ui.theme.CardDark
import com.example.manekelsa.ui.theme.GoldAccent
import com.example.manekelsa.ui.theme.SuccessGreen
import com.example.manekelsa.ui.theme.SurfaceDark
import com.example.manekelsa.viewmodel.WorkerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindWorkersScreen(
    onBack: () -> Unit,
    onWorkerClick: (String) -> Unit,
    viewModel: WorkerViewModel = viewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    val workers by viewModel.allWorkers.collectAsState()

    val filteredWorkers = remember(searchQuery, workers) {
        workers.filter { 
            it.name.contains(searchQuery, ignoreCase = true) || 
            it.skillCategory.contains(searchQuery, ignoreCase = true) 
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Find Workers", color = Color.White) },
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
                .padding(horizontal = 24.dp)
        ) {
            ManeKelsaTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = "Search by name or skill",
                leadingIcon = Icons.Default.Search
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredWorkers) { worker ->
                    WorkerCard(worker = worker, onClick = { onWorkerClick(worker.uid) })
                }
            }
        }
    }
}

@Composable
fun WorkerCard(worker: WorkerProfile, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (worker.photoUrl.isNotEmpty()) {
                AsyncImage(
                    model = worker.photoUrl,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(modifier = Modifier.size(64.dp), shape = CircleShape, color = SurfaceDark) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.padding(16.dp))
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = worker.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = worker.skillCategory, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                Text(text = worker.locality, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                    Text(text = " ${worker.averageRating}", color = Color.White, fontWeight = FontWeight.Bold)
                }
                if (worker.availability) {
                    Surface(
                        color = SuccessGreen.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "AVAILABLE",
                            color = SuccessGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
