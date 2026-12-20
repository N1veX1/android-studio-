package com.example.habittracker

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TrackerColors = lightColorScheme(
    primary = Forest, onPrimary = Color.White,
    primaryContainer = Mint, onPrimaryContainer = Forest,
    secondary = Leaf, background = Paper, surface = Color.White,
    onBackground = Ink, onSurface = Ink, onSurfaceVariant = Muted
)

@Composable
fun HabitTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TrackerColors, typography = TrackerTypography, content = content)
}
