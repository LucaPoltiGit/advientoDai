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

/** Ahorcados y puzzles de las pistas, para volver a jugarlos. */
@Serializable
data object HintGamesRoute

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

/** Casa del juego del 16; [allFurniture] (Tester) muestra todos los muebles y no solo los ganados. */
@Serializable
data class HouseRoute(val allFurniture: Boolean = false)

/** Máquina de monedas del juego del 16. */
@Serializable
data object MachineRoute
