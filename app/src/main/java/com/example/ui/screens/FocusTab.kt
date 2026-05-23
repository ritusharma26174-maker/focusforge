package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PlayArrow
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
fun FocusTab(
    viewModel: AppViewModel,
    onStartFocus: () -> Unit
) {
    val durationOptions = listOf(15, 25, 45, 60, 90, 120)
    var selectedDuration by remember { mutableStateOf(25) }

    val focusTags = listOf("Deep Work", "Coding", "Quiet Study", "Creative Art", "Reflection")
    var selectedTag by remember { mutableStateOf("Deep Work") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateDark)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Applet Banner Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Text(
                text = "DEPTH COMPLIANCE",
                color = ForgeAmber,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            )
            Text(
                text = "Ignite Focus Block",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                textAlign = TextAlign.Center
            )
        }

        // Circular Dial Visualizer
        Box(
            modifier = Modifier
                .size(200.dp)
                .background(SlateCard, shape = CircleShape)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.HourglassTop,
                    contentDescription = null,
                    tint = ForgeCoral,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "$selectedDuration:00",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = TextPrimary,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    text = "MINUTES",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        // Section: Session Config
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "CHOOSE SESSION BLOCK DURATION",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                ),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                durationOptions.take(4).forEach { duration ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selectedDuration == duration) ForgeCoral else SlateMedium)
                            .clickable { selectedDuration = duration }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${duration}m",
                            color = if (selectedDuration == duration) TextPrimary else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "CHOOSE ACTIVE ACTIVITY TAG",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                ),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                focusTags.take(3).forEach { tag ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selectedTag == tag) SlateMedium else SlateCard)
                            .border(
                                border = BorderStroke(1.dp, if (selectedTag == tag) ForgeAmber else Color.Transparent),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedTag = tag }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tag,
                            color = if (selectedTag == tag) ForgeAmber else TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Action Trigger Button
        Button(
            onClick = {
                viewModel.startFocus(selectedDuration)
                onStartFocus()
            },
            colors = ButtonDefaults.buttonColors(containerColor = ForgeAmber),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("start_focus_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = SlateDark
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "FORGE FOCUS BLOCK",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = SlateDark,
                    letterSpacing = 1.5.sp
                )
            )
        }
    }
}
