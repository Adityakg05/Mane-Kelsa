package com.example.manekelsa.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.manekelsa.data.model.WorkerProfile
import com.example.manekelsa.ui.components.GlassCard
import com.example.manekelsa.ui.components.ManeKelsaTextField
import com.example.manekelsa.ui.components.StatusBadge
import com.example.manekelsa.ui.theme.*
import com.example.manekelsa.viewmodel.WorkerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindWorkersScreen(
    onBack: () -> Unit,
    onWorkerClick: (String) -> Unit,
    viewModel: WorkerViewModel = viewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSkill by remember { mutableStateOf<String?>(null) }
    var onlyAvailable by remember { mutableStateOf(false) }
    
    val workers by viewModel.allWorkers.collectAsState()
    
    val skills = remember(workers) {
        workers.map { it.skillCategory }.distinct().sorted()
    }

    val filteredWorkers = remember(searchQuery, selectedSkill, onlyAvailable, workers) {
        workers.filter { 
            val matchesSearch = it.name.contains(searchQuery, ignoreCase = true) || 
                               it.skillCategory.contains(searchQuery, ignoreCase = true) ||
                               it.locality.contains(searchQuery, ignoreCase = true)
            val matchesSkill = selectedSkill == null || it.skillCategory == selectedSkill
            val matchesAvailability = !onlyAvailable || it.availabilityStatus == AvailabilityStatus.AVAILABLE
            
            matchesSearch && matchesSkill && matchesAvailability
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Find Workers", fontWeight = FontWeight.Bold, color = Color.White) },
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
        ) {
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                ManeKelsaTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search by name, skill or area",
                    leadingIcon = Icons.Default.Search
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Filters Row
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = onlyAvailable,
                            onClick = { onlyAvailable = !onlyAvailable },
                            label = { Text("Available Only") },
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = Color.White.copy(alpha = 0.6f),
                                selectedLabelColor = SuccessGreen,
                                selectedContainerColor = SuccessGreen.copy(alpha = 0.1f)
                            )
                        )
                    }
                    items(skills) { skill ->
                        FilterChip(
                            selected = selectedSkill == skill,
                            onClick = { selectedSkill = if (selectedSkill == skill) null else skill },
                            label = { Text(skill) },
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = Color.White.copy(alpha = 0.6f),
                                selectedLabelColor = AccentPurple,
                                selectedContainerColor = AccentPurple.copy(alpha = 0.1f)
                            )
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (filteredWorkers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                        Text("No workers found matching your search.", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredWorkers, key = { it.uid }) { worker ->
                        AdvancedWorkerCard(worker = worker, onClick = { onWorkerClick(worker.uid) })
                    }
                }
            }
        }
    }
}

@Composable
fun AdvancedWorkerCard(worker: WorkerProfile, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        cornerRadius = 28.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Photo
            if (worker.photoUrl.isNotEmpty()) {
                AsyncImage(
                    model = worker.photoUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(
                    modifier = Modifier.size(70.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)
                ) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.padding(20.dp), tint = Color.Gray)
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = worker.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = worker.skillCategory, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Place, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Text(text = " ${worker.locality}", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                }
            }
            
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                    Text(text = " ${String.format("%.1f", worker.averageRating)}", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                StatusBadge(worker.availabilityStatus)
            }
        }
    }
}
