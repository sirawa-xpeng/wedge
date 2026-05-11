package com.example.wedge.navigation

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.wedge.ui.ExpenseViewModel
import com.example.wedge.ui.activity.ActivityScreen
import com.example.wedge.ui.add_expense.AddExpenseScreen
import com.example.wedge.ui.auth.AuthViewModel
import com.example.wedge.ui.chat.ChatScreen
import com.example.wedge.ui.home.HomeScreen
import com.example.wedge.ui.login.LoginScreen
import com.example.wedge.ui.profile.ProfileScreen
import com.example.wedge.ui.revamp.RevampScreen
import com.example.wedge.ui.settings.SettingsScreen
import com.example.wedge.ui.signup.SignupScreen
import com.example.wedge.ui.splash.SplashScreen
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.Firebase

@Composable
fun AppNavHost(
    navController: NavHostController,
    expenseViewModel: ExpenseViewModel,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    val analytics = Firebase.analytics

    // Analytics Listener
    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            val params = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, destination.route)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, "MainActivity")
            }
            analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params)
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose {
            navController.removeOnDestinationChangedListener(listener)
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    val nextRoute = if (authViewModel.currentUser != null) Screen.Home.route else Screen.Login.route
                    navController.navigate(nextRoute) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onSignupClick = { navController.navigate(Screen.Signup.route) },
                viewModel = authViewModel
            )
        }
        composable(Screen.Signup.route) {
            SignupScreen(
                onSignupClick = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                },
                onLoginClick = { navController.popBackStack() },
                viewModel = authViewModel
            )
        }
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = expenseViewModel,
                onAddExpenseClick = { navController.navigate(Screen.AddExpense.route) },
                onRevampClick = { navController.navigate(Screen.Revamp.route) },
                onChatClick = { navController.navigate(Screen.Chat.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) },
                onActivityClick = { navController.navigate(Screen.Activity.route) }
            )
        }
        composable(Screen.Activity.route) {
            ActivityScreen(
                onBackClick = { navController.popBackStack() },
                onDashboardClick = { navController.navigate(Screen.Home.route) },
                onRevampClick = { navController.navigate(Screen.Revamp.route) },
                onAddClick = { navController.navigate(Screen.AddExpense.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) }
            )
        }
        composable(Screen.AddExpense.route) {
            AddExpenseScreen(
                viewModel = expenseViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Revamp.route) {
            RevampScreen(
                onBackClick = { navController.popBackStack() },
                onDashboardClick = { navController.navigate(Screen.Home.route) },
                onProfileClick = { navController.navigate(Screen.Profile.route) },
                onAddClick = { navController.navigate(Screen.AddExpense.route) },
                onActivityClick = { navController.navigate(Screen.Activity.route) }
            )
        }
        composable(Screen.Chat.route) {
            ChatScreen(
                viewModel = expenseViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                onBackClick = { navController.popBackStack() },
                onDashboardClick = { navController.navigate(Screen.Home.route) },
                onRevampClick = { navController.navigate(Screen.Revamp.route) },
                onAddClick = { navController.navigate(Screen.AddExpense.route) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                onActivityClick = { navController.navigate(Screen.Activity.route) }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
