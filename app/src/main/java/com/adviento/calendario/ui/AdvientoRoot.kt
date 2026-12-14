package com.adviento.calendario.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.adviento.calendario.AppContainer
import com.adviento.calendario.BuildConfig
import com.adviento.calendario.ui.navigation.AppNavHost
import com.adviento.calendario.ui.navigation.TopLevelDestination
import com.adviento.calendario.ui.scaffold.AppBottomBar
import com.adviento.calendario.ui.scaffold.AppScaffold
import com.adviento.calendario.ui.theme.AdvientoTheme

@Composable
fun AdvientoRoot(container: AppContainer) {
    // La de prueba va siempre en oscuro (fondo verde pino, como en su celular) para ver el contraste.
    AdvientoTheme(darkTheme = BuildConfig.DEBUG || isSystemInDarkTheme()) {
        val navController = rememberNavController()
        val entry by navController.currentBackStackEntryAsState()
        val treeVisible by container.treeTabVisible.collectAsStateWithLifecycle(initialValue = false)
        val gameVisible by container.gameTabVisible.collectAsStateWithLifecycle(initialValue = false)
        val destinations = TopLevelDestination.entries.filter {
            when (it) {
                TopLevelDestination.Tree -> treeVisible
                TopLevelDestination.Game -> gameVisible
                else -> true
            }
        }
        val current = TopLevelDestination.entries.firstOrNull { destination ->
            !destination.shortcut && entry?.destination?.hierarchy?.any { it.hasRoute(destination.route::class) } == true
        }
        AppScaffold(
            bottomBar = {
                // Solo en las pantallas principales; el detalle y el Tester ocupan toda la pantalla.
                if (current != null) {
                    AppBottomBar(current, destinations) { destination ->
                        if (destination.shortcut) {
                            navController.navigate(destination.route) { launchSingleTop = true }
                            return@AppBottomBar
                        }
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            },
        ) { modifier -> AppNavHost(navController, container, modifier) }
    }
}
