package com.financia.mobile.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.financia.mobile.ui.screens.auth.LoginScreen
import com.financia.mobile.ui.screens.dashboard.DashboardScreen
import com.financia.mobile.ui.theme.ThemeViewModel

@Composable
fun FinancIANavigation(themeViewModel: ThemeViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = { userId ->
                    navController.navigate("dashboard/$userId") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("dashboard/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            DashboardScreen(
                userId = userId,
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("dashboard/{userId}") { inclusive = true }
                    }
                },
                themeViewModel = themeViewModel
            )
        }
    }
}
