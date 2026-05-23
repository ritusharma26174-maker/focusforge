package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppViewModel
import com.example.ui.theme.*

data class WallpaperChoice(
    val name: String,
    val description: String,
    val gradient: Brush
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsState()

    val options = listOf(
        WallpaperChoice(
            name = "Deep space",
            description = "Solid slate charcoal for minimal ocular distraction.",
            gradient = Brush.verticalGradient(colors = listOf(SlateMedium, SlateDark))
        ),
        WallpaperChoice(
            name = "Nebula Dust",
            description = "Ethereal dark violet matching deep celestial work coordinates.",
            gradient = Brush.verticalGradient(colors = listOf(Color(0xFF2E0854), SlateDark))
        ),
        WallpaperChoice(
            name = "Solar Flares",
            description = "Warm orange accents sparking deep forge blocks.",
            gradient = Brush.verticalGradient(colors = listOf(Color(0xFF4A1000), SlateDark))
        ),
        WallpaperChoice(
            name = "Emerald Calm",
            description = "Organic dark green calming physiological scroll-triggers.",
            gradient = Brush.verticalGradient(colors = listOf(Color(0xFF0F3624), SlateDark))
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ambient Themes", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("wallpaper_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateDark)
            )
        },
        containerColor = SlateDark
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "SELECT REVOLUTIONARY FOCUS WALKPAPER",
                    color = TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
            }

            items(options) { style ->
                val isSelected = settings.selectedWallpaper == style.name

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SlateCard)
                        .clickable { viewModel.updateWallpaper(style.name) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Small preview thumbnail box with gradients
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(style.gradient)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = style.name,
                                color = if (isSelected) ForgeAmber else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = style.description,
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.widthIn(max = 200.dp)
                            )
                        }
                    }

                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(ForgeAmber, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = SlateDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
