package com.example.manekelsa.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.manekelsa.ui.screens.*

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(onFinished = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToSignup = { navController.navigate(Screen.Signup.route) },
                onLoginSuccess = { 
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Signup.route) {
            SignupScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onSignupSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToFind = { navController.navigate(Screen.FindWorkers.route) },
                onNavigateToRegister = { navController.navigate(Screen.RegisterWorker.route) },
                onNavigateToDashboard = { navController.navigate(Screen.WorkerDashboard.route) },
                onNavigateToChats = { navController.navigate(Screen.ChatList.route) },
                onNavigateToFavorites = { navController.navigate(Screen.Favorites.route) },
                onNavigateToHistory = { navController.navigate(Screen.BookingHistory.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.BookingHistory.route) {
            BookingHistoryScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.RegisterWorker.route) {
            RegisterWorkerScreen(
                onBack = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate(Screen.WorkerDashboard.route) {
                        popUpTo(Screen.RegisterWorker.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.FindWorkers.route) {
            FindWorkersScreen(
                onBack = { navController.popBackStack() },
                onWorkerClick = { id -> navController.navigate(Screen.WorkerDetail.createRoute(id)) }
            )
        }
        composable(
            route = Screen.WorkerDetail.route,
            arguments = listOf(navArgument("workerId") { type = NavType.StringType })
        ) { backStackEntry ->
            val workerId = backStackEntry.arguments?.getString("workerId") ?: ""
            WorkerDetailScreen(
                workerId = workerId,
                onBackClick = { navController.popBackStack() },
                onNavigateToChat = { chatId, targetName ->
                    navController.navigate(Screen.Chat.createRoute(chatId, targetName))
                }
            )
        }
        composable(Screen.WorkerDashboard.route) {
            WorkerDashboardScreen(
                onBack = { navController.popBackStack() },
                onSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Favorites.route) {
            FavoritesScreen(
                onBack = { navController.popBackStack() },
                onWorkerClick = { id -> navController.navigate(Screen.WorkerDetail.createRoute(id)) }
            )
        }
        composable(Screen.Admin.route) {
            AdminScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.ChatList.route) {
            ChatListScreen(
                onBack = { navController.popBackStack() },
                onChatClick = { chatId, targetName ->
                    navController.navigate(Screen.Chat.createRoute(chatId, targetName))
                }
            )
        }
        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("chatId") { type = NavType.StringType },
                navArgument("targetName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
            val targetName = backStackEntry.arguments?.getString("targetName") ?: ""
            ChatScreen(
                chatId = chatId,
                targetName = targetName,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
