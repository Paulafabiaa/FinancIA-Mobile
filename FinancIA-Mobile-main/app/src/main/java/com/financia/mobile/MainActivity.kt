package com.financia.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.financia.mobile.data.repository.FirebaseAuthRepository
import com.financia.mobile.ui.screens.login.LoginScreen
import com.financia.mobile.ui.screens.login.RegisterScreen
import com.financia.mobile.ui.screens.dashboard.DashboardScreen
import com.financia.mobile.ui.theme.FinancIATheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var firebaseAuthRepository: FirebaseAuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FinancIATheme {
                val navController = rememberNavController()
                var startDestination by remember { mutableStateOf("loading") }
                var isInitialized by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    val userId = firebaseAuthRepository.getCurrentUserId()
                    println("DEBUG - MainActivity - UserId: '$userId'")

                    startDestination = if (!userId.isNullOrEmpty()) "dashboard" else "login"
                    isInitialized = true
                }

                if (isInitialized) {
                    NavHost(navController = navController, startDestination = startDestination) {
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = { userId ->
                                    println("DEBUG - MainActivity - onLoginSuccess: '$userId'")
                                    navController.navigate("dashboard") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                onSignUpClick = {
                                    navController.navigate("register")
                                }
                            )
                        }

                        composable("register") {
                            RegisterScreen(
                                onRegisterSuccess = { userId ->
                                    println("DEBUG - MainActivity - onRegisterSuccess: '$userId'")
                                    navController.navigate("dashboard") {
                                        popUpTo("register") { inclusive = true }
                                    }
                                },
                                onBackClick = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("dashboard") {
                            val userId = firebaseAuthRepository.getCurrentUserId()
                            println("DEBUG - MainActivity - Dashboard userId: '$userId'")

                            if (!userId.isNullOrEmpty()) {
                                DashboardScreen(
                                    userId = userId,
                                    onLogout = {
                                        firebaseAuthRepository.logout()
                                        navController.navigate("login") {
                                            popUpTo("dashboard") { inclusive = true }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
