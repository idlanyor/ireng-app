package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val IrengLightColorScheme = lightColorScheme(
    primary = NeonCyan,                  // Indigo-600
    onPrimary = Color.White,             // White text on primary buttons
    primaryContainer = SlateSurfaceElevated, // Indigo-50
    onPrimaryContainer = NeonCyan,       // Indigo-600 text
    secondary = StableCyan,              // Blue-600
    onSecondary = Color.White,
    tertiary = NeonIndigo,               // Purple-600
    background = SlateBackground,        // Light grayish blue #F8F9FF
    onBackground = NeutralWhite,         // Dark slate #0F172A
    surface = SlateSurface,              // Pure White card
    onSurface = NeutralWhite,            // Dark slate text
    surfaceVariant = SlateSurfaceElevated, // Light lavender/indigo card #EEF2FF
    onSurfaceVariant = NeutralMuted,     // Slate gray text #64748B
    outline = SlateBorder,               // Soft border #E2E8F0
    error = DangerRed,                   // Rose-500
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Set default to false for the beautiful Vibrant Light Palette
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = IrengLightColorScheme,
        typography = Typography,
        content = content
    )
}
