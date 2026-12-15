package com.adviento.calendario.ui.navigation

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

/** Abre un destino de la barra o del menú, guardando y devolviendo el estado de cada pestaña. */
fun NavHostController.openTopLevel(destination: TopLevelDestination) {
    when {
        destination.shortcut -> navigate(destination.route) { launchSingleTop = true }
        // Es la pantalla de base: se vuelve hasta ella. Con navigate + restoreState, después de
        // "Ir al arbolito" desde un día, Navigation devolvía el arbolito guardado en vez del calendario.
        destination == TopLevelDestination.Calendar ->
            popBackStack(destination.route, inclusive = false, saveState = true)
        else -> navigate(destination.route) {
            popUpTo(graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
}
