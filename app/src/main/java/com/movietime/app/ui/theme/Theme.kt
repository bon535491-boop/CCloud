package com.movietime.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.movietime.app.data.model.FontSettings
import com.movietime.app.utils.StorageUtils

// Set of Material typography styles to start with
fun appTypography(fontFamily: FontFamily?): androidx.compose.material3.Typography {
    return androidx.compose.material3.Typography(
        bodyLarge = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.25.sp
        ),
        bodySmall = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.4.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            letterSpacing = 0.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = 0.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.sp
        ),
        titleLarge = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.15.sp
        ),
        titleSmall = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        labelLarge = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.5.sp
        ),
        labelSmall = TextStyle(
            fontFamily = fontFamily ?: FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.5.sp
        )
    )
}

// Dark scheme: near-black background, dark gray surfaces, teal primary
// (a bright teal so it stays readable on the near-black background).
private val DarkColorScheme = darkColorScheme(
    primary = MovieTimeTealLight,
    secondary = MovieTimeTeal,
    tertiary = MovieTimeTealDark,
    background = MovieTimeDarkBackground,
    surface = MovieTimeDarkSurface,
    surfaceVariant = MovieTimeDarkSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = MovieTimeDarkOnSurfaceVariant
)

// Bright white-teal scheme: white background, light gray-blue surfaces,
// dark navy text, teal primary — matches the "سفید و فیروزه‌ای" mockup.
private val LightColorScheme = lightColorScheme(
    primary = MovieTimeTeal,
    secondary = MovieTimeTealDark,
    tertiary = MovieTimeTealLight,
    background = MovieTimeLightBackground,
    surface = MovieTimeLightSurface,
    surfaceVariant = MovieTimeLightSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = MovieTimeLightOnSurface,
    onSurface = MovieTimeLightOnSurface,
    onSurfaceVariant = MovieTimeLightOnSurfaceVariant
)

@Composable
fun MovieTimeTheme(
    themeSettings: ThemeSettings = ThemeSettings(),
    fontSettings: FontSettings = FontSettings(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val darkTheme = when (themeSettings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    // Load font family based on font settings
    val fontFamily = FontManager.loadFontFamily(context, fontSettings.fontType)

    // The user can pick a custom accent color in Settings; it replaces
    // the default primary while the near-black (dark) / white (light)
    // backgrounds stay. Dynamic (wallpaper) colors are deliberately not
    // used so MovieTime always keeps its own identity: teal in both modes.
    //
    // The saved accent is the old red default (or the old sky blue) for
    // installs from before the white-teal theme: treat both as "no custom
    // accent", so those users get the teal theme as well. Anyone who
    // picked a different color in Settings keeps that color.
    val hasCustomAccent = themeSettings.primaryColor != defaultPrimaryColor &&
        themeSettings.primaryColor != MovieTimeRed &&
        themeSettings.primaryColor != MovieTimeSky
    val colorScheme = if (hasCustomAccent) {
        if (darkTheme) {
            darkColorScheme(
                primary = themeSettings.primaryColor,
                secondary = themeSettings.primaryColor,
                tertiary = themeSettings.primaryColor,
                background = MovieTimeDarkBackground,
                surface = MovieTimeDarkSurface,
                surfaceVariant = MovieTimeDarkSurfaceVariant,
                onPrimary = Color.White,
                onSecondary = Color.White,
                onTertiary = Color.White,
                onBackground = Color.White,
                onSurface = Color.White,
                onSurfaceVariant = MovieTimeDarkOnSurfaceVariant
            )
        } else {
            lightColorScheme(
                primary = themeSettings.primaryColor,
                secondary = themeSettings.primaryColor,
                tertiary = themeSettings.primaryColor,
                background = MovieTimeLightBackground,
                surface = MovieTimeLightSurface,
                surfaceVariant = MovieTimeLightSurfaceVariant,
                onPrimary = Color.White,
                onSecondary = Color.White,
                onTertiary = Color.White,
                onBackground = MovieTimeLightOnSurface,
                onSurface = MovieTimeLightOnSurface,
                onSurfaceVariant = MovieTimeLightOnSurfaceVariant
            )
        }
    } else if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = appTypography(fontFamily),
        content = content
    )
}
