package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BibleDarkGoldAccent,
    secondary = BibleMutedBronze,
    tertiary = Color(0xFFCBB796),
    background = BibleDeepNavyBackground,
    surface = BibleDarkSurface,
    onPrimary = Color(0xFF1E1100),
    onSecondary = Color.Black,
    onBackground = BibleLightText,
    onSurface = BibleLightText,
    surfaceVariant = Color(0xFF262A3B),
    onSurfaceVariant = Color(0xFFD0CBD9)
)

private val LightColorScheme = lightColorScheme(
    primary = BibleGoldPrimary,
    secondary = BibleBronzeSecondary,
    tertiary = Color(0xFF4A341E),
    background = BibleIvoryBackground,
    surface = BibleWarmSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = BibleDarkText,
    onSurface = BibleDarkText,
    surfaceVariant = Color(0xFFF0EBE3),
    onSurfaceVariant = Color(0xFF53483D)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
