package com.musictime.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val LightColors = lightColorScheme(
    primary = Color(0xFF0D9488),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCFBF1),
    onPrimaryContainer = Color(0xFF04211C),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7F5EE),
    onSecondaryContainer = Color(0xFF04211C),
    background = Color(0xFFF7FAF9),
    onBackground = Color(0xFF10201C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF10201C),
    surfaceVariant = Color(0xFFE2EFEC),
    onSurfaceVariant = Color(0xFF3E5751),
    outline = Color(0xFF8FA8A2)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2DD4BF),
    onPrimary = Color(0xFF03211C),
    primaryContainer = Color(0xFF0B3D35),
    onPrimaryContainer = Color(0xFF99F6E4),
    secondary = Color(0xFF5EEAD4),
    onSecondary = Color(0xFF03211C),
    secondaryContainer = Color(0xFF123B34),
    onSecondaryContainer = Color(0xFFCCFBF1),
    background = Color(0xFF0B100F),
    onBackground = Color(0xFFE6F2EF),
    surface = Color(0xFF121A18),
    onSurface = Color(0xFFE6F2EF),
    surfaceVariant = Color(0xFF1D2A27),
    onSurfaceVariant = Color(0xFFA7C4BC),
    outline = Color(0xFF4A615B)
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
