package com.financia.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.financia.mobile.data.repository.FirebaseAuthRepository
import com.financia.mobile.ui.screens.login.LoginScreen
import com.financia.mobile.ui.screens.login.RegisterScreen
import com.financia.mobile.ui.screens.dashboard.DashboardScreen
import com.financia.mobile.ui.screens.profile.ProfileScreen
import com.financia.mobile.ui.screens.onboarding.OnboardingScreen
import com.financia.mobile.ui.screens.scanner.QRScannerScreen
import com.financia.mobile.ui.screens.stats.StatisticsScreen
import com.financia.mobile.ui.theme.FinancIATheme
import com.financia.mobile.ui.theme.ThemeViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var firebaseAuthRepository: FirebaseAuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val isDark by themeViewModel.isDarkMode.collectAsState()

            FinancIATheme(darkTheme = isDark) {
                val navController = rememberNavController()
                var startDestination by remember { mutableStateOf("loading") }
                var isInitialized by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    val isOnboardingCompleted = firebaseAuthRepository.sessionManager.isOnboardingCompleted()
                    val userId = firebaseAuthRepository.getCurrentUserId()

                    themeViewModel.setDarkMode(firebaseAuthRepository.sessionManager.isDarkMode())

                    startDestination = when {
                        !isOnboardingCompleted -> "onboarding"
                        !userId.isNullOrEmpty() -> "dashboard"
                        else -> "login"
                    }
                    isInitialized = true
                }

                if (isInitialized) {
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(400)) },
                        exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(400)) },
                        popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(400)) },
                        popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(400)) }
                    ) {
                        composable("onboarding") {
                            OnboardingScreen(onFinish = {
                                firebaseAuthRepository.sessionManager.saveOnboardingCompleted()
                                navController.navigate("login") { popUpTo("onboarding") { inclusive = true } }
                            })
                        }
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = { navController.navigate("dashboard") { popUpTo("login") { inclusive = true } } },
                                onSignUpClick = { navController.navigate("register") }
                            )
                        }
                        composable("register") {
                            RegisterScreen(
                                onRegisterSuccess = { navController.navigate("dashboard") { popUpTo("register") { inclusive = true } } },
                                onBackClick = { navController.popBackStack() }
                            )
                        }

                        // ✅ DASHBOARD CORREGIDO
                        composable("dashboard") { backStackEntry ->
                            val userId = firebaseAuthRepository.getCurrentUserId() ?: ""
                            val qrResult = backStackEntry.savedStateHandle.get<String>("qr_result")

                            DashboardScreen(
                                userId = userId,
                                qrResult = qrResult,
                                onScanClick = { navController.navigate("qr_scanner") },
                                onStatsClick = { navController.navigate("statistics") },
                                onProfileClick = { navController.navigate("profile") }, // ✅ Pasamos solo esto
                                themeViewModel = themeViewModel
                                // ❌ onLogout FUE ELIMINADO
                            )
                            if (qrResult != null) backStackEntry.savedStateHandle.remove<String>("qr_result")
                        }

                        composable("profile") {
                            ProfileScreen(
                                onBackClick = { navController.popBackStack() },
                                onLogout = {
                                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                                },
                                themeViewModel = themeViewModel
                            )
                        }

                        composable("qr_scanner") {
                            QRScannerScreen(
                                onQrScanned = { result ->
                                    navController.previousBackStackEntry?.savedStateHandle?.set("qr_result", result)
                                    navController.popBackStack()
                                },
                                onClose = { navController.popBackStack() }
                            )
                        }
                        composable("statistics") {
                            val userId = firebaseAuthRepository.getCurrentUserId() ?: ""
                            StatisticsScreen(userId = userId, onBackClick = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
