package com.adviento.calendario.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Navidad de verano: jacarandá, noche tibia, lamparitas y ciruelas.
private val Jacaranda = Color(0xFF4B3A8C)
private val JacarandaLight = Color(0xFFC9BDFB)
private val JacarandaPale = Color(0xFFE2DCFA)
private val Night = Color(0xFF231B4D)
private val NightDeep = Color(0xFF171233)
private val NightRaised = Color(0xFF2E2560)
private val Sky = Color(0xFFEFF2FB)
private val White = Color(0xFFFFFFFF)
private val Bulb = Color(0xFFFFC94A)
private val BulbDark = Color(0xFF6B4E00)
private val Plum = Color(0xFF9C1F4B)
private val PlumLight = Color(0xFFFFB1C6)
private val Slate = Color(0xFF534D70)
private val Mist = Color(0xFFC6C1DE)

internal val LightColors = lightColorScheme(
    primary = Jacaranda,
    onPrimary = White,
    primaryContainer = JacarandaPale,
    onPrimaryContainer = Night,
    secondary = BulbDark,
    onSecondary = White,
    secondaryContainer = Bulb,
    onSecondaryContainer = Night,
    background = Sky,
    onBackground = Night,
    surface = Sky,
    onSurface = Night,
    surfaceVariant = JacarandaPale,
    onSurfaceVariant = Slate,
    outline = Slate,
    outlineVariant = Mist,
    error = Plum,
    onError = White,
)

internal val DarkColors = darkColorScheme(
    primary = JacarandaLight,
    onPrimary = Night,
    primaryContainer = Jacaranda,
    onPrimaryContainer = White,
    secondary = Bulb,
    onSecondary = Night,
    secondaryContainer = Bulb,
    onSecondaryContainer = Night,
    background = NightDeep,
    onBackground = Sky,
    surface = NightDeep,
    onSurface = Sky,
    surfaceVariant = NightRaised,
    onSurfaceVariant = Mist,
    outline = Mist,
    outlineVariant = Slate,
    error = PlumLight,
    onError = NightDeep,
)
