package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AccentGold,
    secondary = ModelGreen,
    tertiary = AccentGold,
    background = DeepSlateBg,
    surface = CardSlate,
    onPrimary = DeepSlateBg,
    onSecondary = White,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = BorderSlate,
    onSurfaceVariant = TextMuted
)

private val LightColorScheme = lightColorScheme(
    primary = DeepGold,
    secondary = ModelGreen,
    tertiary = AccentGold,
    background = Color(0xFFF8FAFC), // Slate light
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = DeepSlateBg,
    onSurface = DeepSlateBg,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = SoftSlate
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force modern dark-slate theme by default for that "AI Copilot" look
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
