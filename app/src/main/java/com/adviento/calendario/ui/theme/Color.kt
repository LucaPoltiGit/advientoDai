package com.adviento.calendario.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Navidad cálida: pino, arándano y dorado de cinta, sobre blanco nieve.
private val Pine = Color(0xFF1E4A3B)
private val PineLight = Color(0xFF9FCDB5)
private val PineNight = Color(0xFF12241D)
private val PineNightRaised = Color(0xFF1B3229)
private val Sage = Color(0xFFDCE9DF)
private val SageDeep = Color(0xFF2C5A47)
private val Cranberry = Color(0xFFA3303F)
private val CranberryLight = Color(0xFFF0A9B1)
private val CranberryPale = Color(0xFFF7E1E1)
private val CranberryDeep = Color(0xFF6E1A27)
private val Gold = Color(0xFFC9A24B)
private val GoldLight = Color(0xFFE6C77E)
private val GoldPale = Color(0xFFF5EBCF)
private val GoldDeep = Color(0xFF5C4614)
private val Snow = Color(0xFFF6F7F3)
private val White = Color(0xFFFFFFFF)
private val Ink = Color(0xFF1C2622)
private val InkMuted = Color(0xFF5B6A63)
private val Frost = Color(0xFFD3DCD5)
private val FrostNight = Color(0xFF3A4D44)
private val SnowMuted = Color(0xFFB9C7BF)
private val Mist = Color(0xFFE6ECE7)
private val MistNight = Color(0xFF263D33)

internal val LightColors = lightColorScheme(
    primary = Pine,
    onPrimary = White,
    primaryContainer = Sage,
    onPrimaryContainer = Pine,
    secondary = Cranberry,
    onSecondary = White,
    secondaryContainer = CranberryPale,
    onSecondaryContainer = CranberryDeep,
    tertiary = Gold,
    onTertiary = Ink,
    tertiaryContainer = GoldPale,
    onTertiaryContainer = GoldDeep,
    background = Snow,
    onBackground = Ink,
    surface = Snow,
    onSurface = Ink,
    surfaceContainerLowest = White,
    surfaceContainerLow = White,
    surfaceContainer = Mist,
    surfaceContainerHigh = Mist,
    surfaceContainerHighest = Mist,
    surfaceVariant = Sage,
    onSurfaceVariant = InkMuted,
    outline = InkMuted,
    outlineVariant = Frost,
    error = Cranberry,
    onError = White,
)

internal val DarkColors = darkColorScheme(
    primary = PineLight,
    onPrimary = PineNight,
    primaryContainer = SageDeep,
    onPrimaryContainer = Sage,
    secondary = CranberryLight,
    onSecondary = CranberryDeep,
    secondaryContainer = Cranberry,
    onSecondaryContainer = White,
    tertiary = GoldLight,
    onTertiary = PineNight,
    tertiaryContainer = GoldDeep,
    onTertiaryContainer = GoldPale,
    background = PineNight,
    onBackground = Snow,
    surface = PineNight,
    onSurface = Snow,
    surfaceContainerLowest = PineNightRaised,
    surfaceContainerLow = PineNightRaised,
    surfaceContainer = MistNight,
    surfaceContainerHigh = MistNight,
    surfaceContainerHighest = MistNight,
    surfaceVariant = PineNightRaised,
    onSurfaceVariant = SnowMuted,
    outline = SnowMuted,
    outlineVariant = FrostNight,
    error = CranberryLight,
    onError = CranberryDeep,
)
