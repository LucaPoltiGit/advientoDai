package com.adviento.calendario.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.adviento.calendario.AppContainer
import com.adviento.calendario.BuildConfig
import com.adviento.calendario.model.AppSettings
import com.adviento.calendario.ui.components.SystemBarsStyle
import com.adviento.calendario.ui.navigation.AppNavHost
import com.adviento.calendario.ui.navigation.TopLevelDestination
import com.adviento.calendario.ui.navigation.openTopLevel
import com.adviento.calendario.ui.scaffold.AppBottomBar
import com.adviento.calendario.ui.scaffold.AppMenu
import com.adviento.calendario.ui.scaffold.AppScaffold
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.toStyle
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

@Composable
fun AdvientoRoot(container: AppContainer) {
    val settings by remember(container) {
        container.appSettingsRepository.settings.catch { if (it is IOException) emit(AppSettings()) else throw it }
    }.collectAsStateWithLifecycle(initialValue = null)
    // Hasta saber qué colores se eligieron no se dibuja nada, así no se ve un cambio de tema al abrir.
    val loaded = settings ?: return
    // La de prueba arranca en oscuro (fondo verde pino, como en su celular) para ver el contraste.
    val style = loaded.theme.toStyle(systemDark = BuildConfig.DEBUG || isSystemInDarkTheme())
    SystemBarsStyle(darkTheme = style.isDark)
    AdvientoTheme(style) { AdvientoApp(container) }
}

@Composable
private fun AdvientoApp(container: AppContainer) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val treeVisible by container.treeTabVisible.collectAsStateWithLifecycle(initialValue = false)
    val gameVisible by container.gameTabVisible.collectAsStateWithLifecycle(initialValue = false)
    val current = TopLevelDestination.entries.firstOrNull { destination ->
        !destination.shortcut && entry?.destination?.hierarchy?.any { it.hasRoute(destination.route::class) } == true
    }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawer,
        // Se abre solo con el botón: deslizar desde el borde se pisaba con dibujar en el arbolito.
        gesturesEnabled = drawer.isOpen,
        drawerContent = {
            AppMenu(current, TopLevelDestination.inMenu(gameVisible)) { destination ->
                // Primero se cierra: los juegos giran la pantalla y el menú podía quedar abierto al volver.
                scope.launch {
                    drawer.close()
                    if (destination != current) navController.openTopLevel(destination)
                }
            }
        },
    ) {
        AppScaffold(
            bottomBar = {
                // Solo en las pantallas principales; el detalle y el Tester ocupan toda la pantalla.
                if (current != null) {
                    AppBottomBar(
                        current = current,
                        destinations = TopLevelDestination.inBar(treeVisible, gameVisible),
                        onSelect = navController::openTopLevel,
                    )
                }
            },
        ) { modifier -> AppNavHost(navController, container, onOpenMenu = { scope.launch { drawer.open() } }, modifier) }
    }
    if (drawer.isOpen) BackHandler { scope.launch { drawer.close() } }
}
