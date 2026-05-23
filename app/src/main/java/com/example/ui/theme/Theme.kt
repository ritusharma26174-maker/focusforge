package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ForgeAmber,
    secondary = ForgeCoral,
    tertiary = ForgeGold,
    background = SlateDark,
    surface = SlateMedium,
    onPrimary = SlateDark,
    onSecondary = SlateDark,
    onTertiary = SlateDark,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    error = AlertRed
)

@Composable
fun FocusForgeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
