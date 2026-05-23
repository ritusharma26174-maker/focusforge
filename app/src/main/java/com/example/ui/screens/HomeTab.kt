package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@Composable
fun HomeTab(viewModel: AppViewModel) {
    val settings by viewModel.userSettings.collectAsState()
    val blockedAppsList by viewModel.blockedApps.collectAsState()
    val focusSessionsList by viewModel.focusSessions.collectAsState()
    val usageLogsList by viewModel.usageLogs.collectAsState()

    // Calculations
    val totalFocusSessionsCompleted = focusSessionsList.filter { it.isSuccess }.size
    val totalFocusMinutes = focusSessionsList.filter { it.isSuccess }.sumOf { it.durationMinutes }
    val blockCountAmount = usageLogsList.sumOf { it.blockCounter }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Welcoming Headline
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = "FOCUS WORKSPACE",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = ForgeAmber,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                )
                Text(
                    text = if (settings.isUserSignedIn) "Welcome, ${settings.userEmail?.substringBefore("@")}" else "Welcome, Smithereens",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                )
            }
        }

        // Stats Box Showcase Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatPanelBox(
                    modifier = Modifier.weight(1f),
                    title = "Work Forged",
                    value = "${totalFocusMinutes}m",
                    subtext = "$totalFocusSessionsCompleted Blocks done",
                    icon = Icons.Default.Whatshot,
                    tint = ForgeAmber
                )
                StatPanelBox(
                    modifier = Modifier.weight(1f),
                    title = "Intercepts",
                    value = "$blockCountAmount",
                    subtext = "Distraction shields",
                    icon = Icons.Default.Security,
                    tint = ForgeCoral
                )
            }
        }

        // Strict Shield Configuration Box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(0.75f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, spacing = 6) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = ForgeGold, modifier = Modifier.size(18.dp))
                            Text(
                                text = "STRICT SHIELD MODE",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 16.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Blocks distracting apps 24/7 if enabled, regardless of active focus sessions.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                    Switch(
                        checked = settings.isStrictMode,
                        onCheckedChange = { viewModel.toggleStrictMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SlateMedium,
                            checkedTrackColor = ForgeAmber,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = SlateMedium
                        ),
                        modifier = Modifier
                            .weight(0.25f, fill = false)
                            .testTag("strict_mode_switch")
                    )
                }
            }
        }

        // Section Title: Block Matrix
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE FORGE SHIELDS",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 15.sp
                    )
                )
                Text(
                    text = "${blockedAppsList.size} apps configured",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            }
        }

        if (blockedAppsList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SlateCard),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.HourglassDisabled, contentDescription = null, tint = TextMuted, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No apps in block index. Configure them in Limits.",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            items(blockedAppsList) { blockedApp ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SlateMedium)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(SlateCard, shape = RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = blockedApp.appName.take(1).uppercase(),
                                color = ForgeCoral,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = blockedApp.appName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = blockedApp.packageName,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted, fontSize = 11.sp)
                            )
                        }
                    }
                    if (blockedApp.dailyLimitMinutes > 0) {
                        Box(
                            modifier = Modifier
                                .background(ForgeAmber.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${blockedApp.dailyLimitMinutes} min limit",
                                color = ForgeAmber,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .background(SuccessGreen.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Focus Locked",
                                color = SuccessGreen,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Row(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    spacing: Int,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = verticalAlignment
    ) {
        val count = spacing
        content()
    }
}

@Composable
fun StatPanelBox(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtext: String,
    icon: ImageVector,
    tint: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SlateCard)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtext,
                style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted, fontSize = 11.sp)
            )
        }
    }
}
