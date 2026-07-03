package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = ExtraDarkGreen,
    primaryContainer = ForestGreen,
    onPrimaryContainer = Ivory,
    secondary = Gold,
    onSecondary = ExtraDarkGreen,
    background = ExtraDarkGreen,
    onBackground = Ivory,
    surface = DarkGreen,
    onSurface = Ivory,
    surfaceVariant = ForestGreen,
    onSurfaceVariant = Ivory,
    error = Color(0xFFE74C3C),
    onError = Ivory
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Ivory,
    primaryContainer = Gold,
    onPrimaryContainer = ForestGreen,
    secondary = Gold,
    onSecondary = ExtraDarkGreen,
    background = Ivory,
    onBackground = ForestGreen,
    surface = Color.White,
    onSurface = ForestGreen,
    surfaceVariant = Color(0xFFF6F5F2),
    onSurfaceVariant = ForestGreen,
    error = Color(0xFFE74C3C),
    onError = Ivory
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // We disable dynamicColor by default to guarantee our curated visual identity matches the user intent perfectly
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
