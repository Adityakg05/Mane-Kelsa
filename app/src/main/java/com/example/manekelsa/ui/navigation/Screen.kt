package com.example.manekelsa.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Home : Screen("home")
    object RegisterWorker : Screen("register_worker")
    object FindWorkers : Screen("find_workers")
    object WorkerDetail : Screen("worker_detail/{workerId}") {
        fun createRoute(workerId: String) = "worker_detail/$workerId"
    }
    object WorkerDashboard : Screen("worker_dashboard")
    object Settings : Screen("settings")
    object ChatList : Screen("chat_list")
    object Chat : Screen("chat/{chatId}/{targetName}") {
        fun createRoute(chatId: String, targetName: String) = "chat/$chatId/$targetName"
    }
    object Favorites : Screen("favorites")
    object Admin : Screen("admin")
    object BookingHistory : Screen("booking_history")
}
