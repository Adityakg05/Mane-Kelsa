package com.example.manekelsa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.manekelsa.ui.theme.SurfaceDark
import com.example.manekelsa.viewmodel.AuthViewModel
import com.example.manekelsa.viewmodel.UserViewModel
import com.example.manekelsa.viewmodel.WorkerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onWorkerClick: (String) -> Unit,
    userViewModel: UserViewModel = viewModel(),
    workerViewModel: WorkerViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val user by authViewModel.user.collectAsState()
    val favorites by userViewModel.favorites.collectAsState()
    val workers by workerViewModel.allWorkers.collectAsState()

    LaunchedEffect(user) {
        user?.let { userViewModel.loadFavorites(it.uid) }
    }

    val favoriteWorkers = workers.filter { favorites.contains(it.uid) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorites", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = SurfaceDark
    ) { padding ->
        if (favoriteWorkers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Favorite, null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                    Text("No favorites yet", color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favoriteWorkers) { worker ->
                    AdvancedWorkerCard(worker = worker, onClick = { onWorkerClick(worker.uid) })
                }
            }
        }
    }
}
