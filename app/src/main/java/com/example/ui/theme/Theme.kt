package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val BabaYagaDarkScheme = darkColorScheme(
    primary = NeonCrimson,
    onPrimary = CleanCream,
    secondary = ContinentalGold,
    onSecondary = ObsidianNight,
    tertiary = NeonCyan,
    onTertiary = ObsidianNight,
    background = ObsidianNight,
    onBackground = CleanCream,
    surface = DeepPlum,
    onSurface = CleanCream,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = MutedSteel,
    outline = PanelBorder,
    error = HealthRed,
    onError = CleanCream
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BabaYagaDarkScheme,
        typography = AppTypography,
        content = content
    )
}
