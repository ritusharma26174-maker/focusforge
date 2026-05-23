package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.theme.*

@Composable
fun LimitsTab(viewModel: AppViewModel) {
    val blockedAppsList by viewModel.blockedApps.collectAsState()
    var customPackageInput by remember { mutableStateOf("") }
    var customLabelInput by remember { mutableStateOf("") }

    val presetApps = listOf(
        "com.instagram.android" to "Instagram",
        "com.facebook.katana" to "Facebook",
        "com.twitter.android" to "Twitter",
        "com.zhiliaoapp.musically" to "TikTok",
        "com.google.android.youtube" to "YouTube"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Applet Title
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = "DISTRACTION BARRIERS",
                    color = ForgeAmber,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                )
                Text(
                    text = "Configure App Shielding",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        // Add custom app card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ADD CUSTOM APPLICATION BARRIER",
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customLabelInput,
                        onValueChange = { customLabelInput = it },
                        placeholder = { Text("App Name (e.g., Netflix)", color = TextMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = ForgeCoral,
                            unfocusedBorderColor = SlateMedium,
                            focusedContainerColor = SlateDark,
                            unfocusedContainerColor = SlateDark
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_label_field")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = customPackageInput,
                        onValueChange = { customPackageInput = it },
                        placeholder = { Text("Android Package (e.g., com.netflix.mediaclient)", color = TextMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = ForgeCoral,
                            unfocusedBorderColor = SlateMedium,
                            focusedContainerColor = SlateDark,
                            unfocusedContainerColor = SlateDark
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_package_field")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (customPackageInput.isNotBlank() && customLabelInput.isNotBlank()) {
                                viewModel.addNewBlockedApp(customPackageInput.trim(), customLabelInput.trim())
                                customPackageInput = ""
                                customLabelInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForgeCoral),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("add_custom_app_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = TextPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ADD TO BLOCK REGISTRY", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Preset Distraction Toggles Selection
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateMedium),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "QUICK PRESET DISTRACTIONS",
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presetApps.take(3).forEach { (pkg, label) ->
                            val isCurrentlyBlocked = blockedAppsList.any { it.packageName == pkg && it.isBlockedSetting }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isCurrentlyBlocked) ForgeAmber.copy(alpha = 0.25f) else SlateCard)
                                    .clickable { viewModel.toggleBlockedApp(pkg, label) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = if (isCurrentlyBlocked) ForgeAmber else TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // List Header
        item {
            Text(
                text = "CONFIGURED BLOCK REGISTRATIONS",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 15.sp
                ),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (blockedAppsList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No blocking filters active yet.", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            items(blockedAppsList) { app ->
                var showSliderPopup by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SlateCard)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = app.appName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted, fontSize = 11.sp)
                            )
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showSliderPopup = !showSliderPopup },
                                modifier = Modifier.testTag("app_timer_action_${app.packageName}")
                            ) {
                                Icon(Icons.Default.Info, contentDescription = "Edit limit", tint = ForgeAmber)
                            }

                            IconButton(
                                onClick = { viewModel.deleteBlockedApp(app) },
                                modifier = Modifier.testTag("app_delete_action_${app.packageName}")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete app", tint = AlertRed)
                            }
                        }
                    }

                    if (app.dailyLimitMinutes > 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Daily Limit: ${app.dailyLimitMinutes} minutes allowed",
                            color = ForgeAmber,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (showSliderPopup) {
                        var sliderValue by remember { mutableStateOf(app.dailyLimitMinutes.toFloat()) }
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Set Daily Screen Limit: ${sliderValue.toInt()} minutes",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Slider(
                                value = sliderValue,
                                onValueChange = { sliderValue = it },
                                valueRange = 0f..180f,
                                steps = 11,
                                modifier = Modifier.testTag("limit_slider_${app.packageName}"),
                                colors = SliderDefaults.colors(
                                    thumbColor = ForgeAmber,
                                    activeTrackColor = ForgeAmber,
                                    inactiveTrackColor = SlateMedium
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        viewModel.updateDailyLimit(app.packageName, sliderValue.toInt())
                                        showSliderPopup = false
                                    }
                                ) {
                                    Text("Apply Limit", color = ForgeCoral, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
