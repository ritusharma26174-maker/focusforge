package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.AppViewModel
import com.example.ui.screens.*
import com.example.ui.theme.FocusForgeTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Handle incoming blocked application trigger from Accessibility Service
        handleBlockedIntent(intent)

        setContent {
            FocusForgeTheme {
                val navController = rememberNavController()
                val settings by viewModel.userSettings.collectAsState()

                // Observe global lockout triggers
                val showLockoutPkg by viewModel.showLockoutTrigger.collectAsState()
                androidx.compose.runtime.LaunchedEffect(showLockoutPkg) {
                    if (showLockoutPkg != null) {
                        navController.navigate("lockout") {
                            launchSingleTop = true
                        }
                    }
                }

                // Decide start destination based on settings state
                val startDestination = when {
                    !settings.isIntroFinished -> "intro"
                    !settings.isUserSignedIn && settings.userEmail == null -> "signin"
                    !viewModel.hasAccessibilityPermission(this) && !viewModel.hasUsageStatsPermission(this) -> "permissions"
                    else -> "main"
                }

                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {
                    composable("intro") {
                        IntroScreen(
                            onFinish = {
                                viewModel.finishIntro()
                                navController.navigate("signin") {
                                    popUpTo("intro") { inclusive = true }
                                }
                            },
                            onNavigateToSignIn = {
                                viewModel.finishIntro()
                                navController.navigate("signin") {
                                    popUpTo("intro") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("signin") {
                        SignInScreen(
                            onSignInSuccess = { email ->
                                viewModel.signInUser(email)
                                navController.navigate("permissions") {
                                    popUpTo("signin") { inclusive = true }
                                }
                            },
                            onSkip = {
                                navController.navigate("permissions") {
                                    popUpTo("signin") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("permissions") {
                        PermissionsSetupScreen(
                            viewModel = viewModel,
                            onContinue = {
                                navController.navigate("main") {
                                    popUpTo("permissions") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("main") {
                        MainTabScreen(
                            viewModel = viewModel,
                            onNavigateToWallpaper = { navController.navigate("wallpaper") },
                            onNavigateToFocusTimer = { navController.navigate("focus_timer") }
                        )
                    }

                    composable("wallpaper") {
                        WallpaperScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable("focus_timer") {
                        FocusTimerScreen(
                            viewModel = viewModel,
                            onFinishFocus = {
                                navController.navigate("main") {
                                    popUpTo("focus_timer") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("lockout") {
                        LockoutScreen(
                            viewModel = viewModel,
                            onReturn = {
                                navController.navigate("main") {
                                    popUpTo("lockout") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleBlockedIntent(intent)
    }

    private fun handleBlockedIntent(intent: Intent?) {
        val blockedPkg = intent?.getStringExtra("BLOCKED_PACKAGE")
        if (blockedPkg != null) {
            viewModel.triggerLockout(blockedPkg)
        }
    }
}
