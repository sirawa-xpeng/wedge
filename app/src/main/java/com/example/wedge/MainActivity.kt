package com.example.wedge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.wedge.ui.add_expense.AddExpenseScreen
import com.example.wedge.ui.chat.ChatScreen
import com.example.wedge.ui.ExpenseViewModel
import com.example.wedge.ui.login.LoginScreen
import com.example.wedge.ui.profile.ProfileScreen
import com.example.wedge.ui.revamp.RevampScreen
import com.example.wedge.ui.settings.SettingsScreen
import com.example.wedge.ui.home.HomeScreen
import com.example.wedge.ui.signup.SignupScreen
import com.example.wedge.ui.splash.SplashScreen
import com.example.wedge.ui.theme.WedgeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WedgeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    ExpenseApp()
                }
            }
        }
    }
}

@Composable
fun ExpenseApp() {
    val navController = rememberNavController()
    val viewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModel.Factory)

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }
        composable("login") {
            LoginScreen(
                onLoginClick = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onSignupClick = { navController.navigate("signup") }
            )
        }
        composable("signup") {
            SignupScreen(
                onSignupClick = {
                    navController.navigate("home") {
                        popUpTo("signup") { inclusive = true }
                    }
                },
                onLoginClick = { navController.popBackStack() }
            )
        }
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onAddExpenseClick = { navController.navigate("add_expense") },
                onRevampClick = { navController.navigate("revamp") },
                onChatClick = { navController.navigate("chat") },
                onProfileClick = { navController.navigate("profile") }
            )
        }
        composable("add_expense") {
            AddExpenseScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("revamp") {
            RevampScreen(
                onBackClick = { navController.popBackStack() },
                onDashboardClick = { navController.navigate("home") },
                onProfileClick = { navController.navigate("profile") },
                onAddClick = { navController.navigate("add_expense") }
            )
        }
        composable("chat") {
            ChatScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable("profile") {
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
                onDashboardClick = { navController.navigate("home") },
                onRevampClick = { navController.navigate("revamp") },
                onAddClick = { navController.navigate("add_expense") },
                onSettingsClick = { navController.navigate("settings") }
            )
        }
        composable("settings") {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onLogoutClick = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
    }
}
