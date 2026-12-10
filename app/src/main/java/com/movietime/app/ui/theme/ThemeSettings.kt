package com.movietime.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

data class ThemeSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val primaryColor: Color = defaultPrimaryColor
    // Removed secondaryColor as it's no longer used
)

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

// Default colors: the white-teal theme uses teal as its default accent
// in both light and dark mode.
val defaultPrimaryColor = Color(0xFF0D9488) // Teal
// Removed defaultSecondaryColor as it's no longer used

// Predefined color options
val colorOptions = listOf(
    Color(0xFF0D9488), // Teal (default)
    Color(0xFF0284C7), // Sky blue
    Color(0xFFE50914), // MovieTime red
    Color(0xFFB81D24), // Dark red
    Color(0xFFFF6D00), // Orange
    Color(0xFF006D32), // Green
    Color(0xFF3B5BA9), // Blue
    Color(0xFF7D5260), // Pink
    Color(0xFFFFB700)  // Gold
)

@Composable
fun rememberThemeSettings(): ThemeSettings {
    return remember { ThemeSettings() }
}