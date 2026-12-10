package com.movietime.app.ui.theme

import androidx.compose.ui.graphics.Color

// MovieTime dark cinematic palette: near-black backgrounds, vivid red primary.
// Kept for the accent migration: installs that saved red (or sky blue)
// are treated as "no custom accent" and get the teal default instead.
val MovieTimeRed = Color(0xFFE50914)
val MovieTimeRedDark = Color(0xFFB81D24)
val MovieTimeRedLight = Color(0xFFFF4D54)

val MovieTimeDarkBackground = Color(0xFF0B0B0F)
val MovieTimeDarkSurface = Color(0xFF16161D)
val MovieTimeDarkSurfaceVariant = Color(0xFF23232E)
val MovieTimeDarkOnSurfaceVariant = Color(0xFFC9C9D1)

// MovieTime sky-light palette (bright sky theme): sky blue primary,
// white background, light gray-blue surfaces, dark navy text.
// Kept for the accent migration (see Theme.kt).
val MovieTimeSky = Color(0xFF0284C7)
val MovieTimeSkyDark = Color(0xFF0369A1)
val MovieTimeSkyLight = Color(0xFF38BDF8)

// MovieTime white-teal palette (the chosen design): teal primary,
// white background, light gray-blue surfaces, dark navy text.
val MovieTimeTeal = Color(0xFF0D9488)
val MovieTimeTealDark = Color(0xFF0F766E)
val MovieTimeTealLight = Color(0xFF2DD4BF)

val MovieTimeLightBackground = Color(0xFFFFFFFF)
val MovieTimeLightSurface = Color(0xFFFFFFFF)
val MovieTimeLightSurfaceVariant = Color(0xFFF1F5F9)
val MovieTimeLightOnSurface = Color(0xFF0F172A)
val MovieTimeLightOnSurfaceVariant = Color(0xFF475569)
