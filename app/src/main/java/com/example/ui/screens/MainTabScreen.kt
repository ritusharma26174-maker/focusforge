package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import com.example.ui.AppViewModel
import com.example.ui.theme.*

enum class AppTab(val displayName: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    FOCUS("Focus", Icons.Default.BrightnessLow),
    LIMITS("Limits", Icons.Default.HourglassDisabled),
    ANALYTICS("Analytics", Icons.Default.BarChart),
    SETTINGS("Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTabScreen(
    viewModel: AppViewModel,
    onNavigateToWallpaper: () -> Unit,
    onNavigateToFocusTimer: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }
    val userSettings by viewModel.userSettings.collectAsState()

    // If focus is active, force navigate to the focus timer
    LaunchedEffect(userSettings.isFocusActive) {
        if (userSettings.isFocusActive) {
            onNavigateToFocusTimer()
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = SlateMedium,
                contentColor = TextSecondary,
                modifier = Modifier.testTag("main_bottom_nav")
            ) {
                AppTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.displayName
                            )
                        },
                        label = { Text(tab.displayName, style = MaterialTheme.typography.bodyMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ForgeAmber,
                            selectedTextColor = ForgeAmber,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = SlateCard
                        ),
                        modifier = Modifier.testTag("tab_${tab.name.lowercase()}")
                    )
                }
            }
        },
        containerColor = SlateDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                AppTab.HOME -> HomeTab(viewModel = viewModel)
                AppTab.FOCUS -> FocusTab(viewModel = viewModel, onStartFocus = onNavigateToFocusTimer)
                AppTab.LIMITS -> LimitsTab(viewModel = viewModel)
                AppTab.ANALYTICS -> AnalyticsTab(viewModel = viewModel)
                AppTab.SETTINGS -> SettingsTab(
                    viewModel = viewModel,
                    onNavigateToWallpaper = onNavigateToWallpaper
                )
            }
        }
    }
}
