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

/** Menú del juego del 16: niveles, casa y máquina de monedas. */
@Serializable
data object GameMenuRoute

/** Un nivel del juego del 16; [day] `null` abre el elegidor de niveles (Tester). */
@Serializable
data class PlatformerRoute(val day: Int? = null)

/** Casa del juego del 16. */
@Serializable
data object HouseRoute
