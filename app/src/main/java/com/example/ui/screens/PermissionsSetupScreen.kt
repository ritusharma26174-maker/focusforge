package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AvTimer
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@Composable
fun PermissionsSetupScreen(
    viewModel: AppViewModel,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    var hasAccessibility by remember { mutableStateOf(viewModel.hasAccessibilityPermission(context)) }
    var hasUsageStats by remember { mutableStateOf(viewModel.hasUsageStatsPermission(context)) }
    var hasOverlay by remember { mutableStateOf(viewModel.hasOverlayPermission(context)) }

    // Recheck permissions whenever window gains focus
    val lifecycleOwner = LocalLifecycleOwner.current
    var lifecycleState by remember { mutableStateOf(lifecycleOwner.lifecycle.currentState) }
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, _ ->
            lifecycleState = lifecycleOwner.lifecycle.currentState
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    
    LaunchedEffect(lifecycleState) {
        hasAccessibility = viewModel.hasAccessibilityPermission(context)
        hasUsageStats = viewModel.hasUsageStatsPermission(context)
        hasOverlay = viewModel.hasOverlayPermission(context)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Text(
                    text = "System Authorization",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Configure System integrations to block distracting apps and calculate custom lock states.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Focus Blocker Accessibility Service
                PermissionTrackerCard(
                    icon = Icons.Default.AccessibilityNew,
                    title = "Accessibility Blocker",
                    description = "Required to intercept distracting apps and direct you to the lockout panel.",
                    isEnabled = hasAccessibility,
                    onRequest = {
                        try {
                            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        } catch (e: Exception) {
                            // Fail-safe
                        }
                    },
                    testTag = "req_accessibility_button"
                )

                // Usage Stats tracker permissions
                PermissionTrackerCard(
                    icon = Icons.Default.AvTimer,
                    title = "Screen Time Auditor",
                    description = "Required to log metrics on active distraction times and app limits.",
                    isEnabled = hasUsageStats,
                    onRequest = {
                        try {
                            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            })
                        } catch (e: Exception) {
                            try {
                                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            } catch (error: Exception) {}
                        }
                    },
                    testTag = "req_usage_button"
                )

                // Overlay permissions (System alerts)
                PermissionTrackerCard(
                    icon = Icons.Default.Layers,
                    title = "System Intercept Screen",
                    description = "Required to show active lockout shields immediately on top of distracting applications.",
                    isEnabled = hasOverlay,
                    onRequest = {
                        try {
                            context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                                data = Uri.parse("package:${context.packageName}")
                            })
                        } catch (e: Exception) {
                            try {
                                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                            } catch (error: Exception) {}
                        }
                    },
                    testTag = "req_overlay_button"
                )
            }

            Button(
                onClick = onContinue,
                enabled = hasAccessibility || hasUsageStats, // Require at least accessibility or usage stats to start
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForgeAmber,
                    disabledContainerColor = SlateCard
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("permissions_continue_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "CONTINUE TO WORKSPACE",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (hasAccessibility || hasUsageStats) SlateDark else TextMuted,
                        letterSpacing = 1.sp
                    )
                )
            }
        }
    }
}

@Composable
fun PermissionTrackerCard(
    icon: ImageVector,
    title: String,
    description: String,
    isEnabled: Boolean,
    onRequest: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SlateCard)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(SlateMedium, shape = RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isEnabled) SuccessGreen else ForgeCoral,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (isEnabled) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Authorized",
                        color = SuccessGreen,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onRequest,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ForgeAmber),
                    border = BorderStroke(1.dp, ForgeAmber),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag(testTag)
                ) {
                    Text("Grant Permission", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
