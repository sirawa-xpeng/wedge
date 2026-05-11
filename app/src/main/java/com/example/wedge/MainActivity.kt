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
import androidx.navigation.compose.rememberNavController
import com.example.wedge.navigation.AppNavHost
import com.example.wedge.ui.ExpenseViewModel
import com.example.wedge.ui.auth.AuthViewModel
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
    val expenseViewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModel.Factory)
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)

    AppNavHost(
        navController = navController,
        expenseViewModel = expenseViewModel,
        authViewModel = authViewModel
    )
}
