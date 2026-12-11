package com.musictime.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class ThemeMode { SYSTEM, LIGHT, DARK }

object Pastel {
    val Pink = Color(0xFFF9C6E8)
    val PinkDeep = Color(0xFFF2A9D8)
    val Lavender = Color(0xFFDCD6F7)
    val Mint = Color(0xFFB9E7C9)
    val Yellow = Color(0xFFFFE082)
    val Peach = Color(0xFFFFD3B6)
    val Sky = Color(0xFFBDE0FE)
    val Navy = Color(0xFF38507E)
    val all = listOf(Pink, Lavender, Mint, Yellow, Peach, Sky)
    fun forIndex(index: Int): Color = all[((index % all.size) + all.size) % all.size]
    fun forName(name: String): Color = forIndex(name.hashCode())
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF38507E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCD6F7),
    onPrimaryContainer = Color(0xFF22345A),
    secondary = Color(0xFFB84A8F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF9C6E8),
    onSecondaryContainer = Color(0xFF57153F),
    tertiary = Color(0xFF8A6D00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE082),
    onTertiaryContainer = Color(0xFF4A3A00),
    background = Color(0xFFF3F1FA),
    onBackground = Color(0xFF1E2A44),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E2A44),
    surfaceVariant = Color(0xFFE9E4F8),
    onSurfaceVariant = Color(0xFF5A6B8C),
    outline = Color(0xFFB9C2DC)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFAFC4F5),
    onPrimary = Color(0xFF16264A),
    primaryContainer = Color(0xFF2A3766),
    onPrimaryContainer = Color(0xFFDCE6FF),
    secondary = Color(0xFFF2A9D8),
    onSecondary = Color(0xFF57153F),
    secondaryContainer = Color(0xFF5C2A4A),
    onSecondaryContainer = Color(0xFFFBDDF0),
    tertiary = Color(0xFFFFE082),
    onTertiary = Color(0xFF4A3A00),
    tertiaryContainer = Color(0xFF5A4A12),
    onTertiaryContainer = Color(0xFFFFF0C2),
    background = Color(0xFF12172B),
    onBackground = Color(0xFFE8ECFA),
    surface = Color(0xFF1B2240),
    onSurface = Color(0xFFE8ECFA),
    surfaceVariant = Color(0xFF232C52),
    onSurfaceVariant = Color(0xFFAFBADB),
    outline = Color(0xFF46548A)
)

@Composable
fun MusicTimeTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
