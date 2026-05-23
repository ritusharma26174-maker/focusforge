package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@Composable
fun FocusTimerScreen(
    viewModel: AppViewModel,
    onFinishFocus: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()
    val timerSecondsRemaining by viewModel.timerSecondsRemaining.collectAsState()

    val totalDurationSeconds = settings.focusDurationMinutes * 60
    val progress = if (totalDurationSeconds > 0) {
        timerSecondsRemaining.toFloat() / totalDurationSeconds.toFloat()
    } else {
        0f
    }

    val minutes = timerSecondsRemaining / 60
    val seconds = timerSecondsRemaining % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    // Animated glow effect
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val animatedGlowSize by infiniteTransition.animateFloat(
        initialValue = 180f,
        targetValue = 210f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_size"
    )

    // Define background gradient depending on selected wallpaper
    val wallpaperGradient = when (settings.selectedWallpaper) {
        "Nebula Dust" -> Brush.verticalGradient(colors = listOf(Color(0xFF2E0854), SlateDark))
        "Solar Flares" -> Brush.verticalGradient(colors = listOf(Color(0xFF4A1000), SlateDark))
        "Emerald Calm" -> Brush.verticalGradient(colors = listOf(Color(0xFF0F3624), SlateDark))
        else -> Brush.verticalGradient(colors = listOf(SlateMedium, SlateDark))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(wallpaperGradient)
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
            // Header information tag
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 30.dp)
            ) {
                Text(
                    text = "FORGE SESSION ACTIVE",
                    color = ForgeAmber,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Let's work. Put your phone face-down.",
                    style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                    textAlign = TextAlign.Center
                )
            }

            // Glowing layout Countdown Box
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                // Circle outer border progress
                CircularProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxSize(),
                    color = ForgeCoral,
                    strokeWidth = 10.dp,
                    trackColor = SlateMedium
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HourglassBottom,
                        contentDescription = null,
                        tint = ForgeAmber,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = timeFormatted,
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 48.sp
                        )
                    )
                    Text(
                        text = "REMAINING",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Interactive quotes / motivation
            Text(
                text = "\"The only way to do deep work is to forge blocks of absolute focus.\"",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = TextSecondary
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            // Fail-safe Cancel
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (settings.isStrictMode) {
                    Box(
                        modifier = Modifier
                            .background(ForgeCoral.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "STRICT SHIELD LOCKOUT ACTIVE",
                            color = ForgeCoral,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.stopFocus(success = false)
                            onFinishFocus()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SlateCard),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("abort_focus_button"),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Text(
                            text = "ABANDON SESSION",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = AlertRed,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
