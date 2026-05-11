package com.example.wedge.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Home : Screen("home")
    object Activity : Screen("activity")
    object AddExpense : Screen("add_expense")
    object Revamp : Screen("revamp")
    object Chat : Screen("chat")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
}
