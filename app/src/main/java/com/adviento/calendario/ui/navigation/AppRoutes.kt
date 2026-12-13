package com.adviento.calendario.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object CalendarRoute

@Serializable
data class DayRoute(val day: Int)

@Serializable
data object AlbumRoute

@Serializable
data class DrawingRoute(val day: Int)

@Serializable
data object VouchersRoute

@Serializable
data object FoundRoute

@Serializable
data object TreeRoute

@Serializable
data object SettingsRoute

@Serializable
data object TesterRoute

/** Juego del 16 (por ahora solo en la de prueba, desde el Tester). */
@Serializable
data object PlatformerRoute

/** Casa del juego del 16 (por ahora solo en la de prueba, desde el Tester). */
@Serializable
data object HouseRoute
