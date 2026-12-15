package com.adviento.calendario.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.adviento.calendario.AppContainer
import com.adviento.calendario.BuildConfig
import com.adviento.calendario.ui.screens.album.AlbumNavigation
import com.adviento.calendario.ui.screens.calendar.CalendarNavigation
import com.adviento.calendario.ui.screens.day.DayNavigation
import com.adviento.calendario.ui.screens.drawing.DrawingNavigation
import com.adviento.calendario.ui.screens.settings.SettingsNavigation
import com.adviento.calendario.ui.screens.found.FoundNavigation
import com.adviento.calendario.ui.screens.game.GameMenuNavigation
import com.adviento.calendario.ui.screens.platformer.PlatformerNavigation
import com.adviento.calendario.ui.screens.hintgames.HintGamesNavigation
import com.adviento.calendario.ui.screens.house.HouseNavigation
import com.adviento.calendario.ui.screens.machine.MachineNavigation
import com.adviento.calendario.ui.screens.tester.TesterNavigation
import com.adviento.calendario.ui.screens.tree.TreeNavigation
import com.adviento.calendario.ui.screens.vouchers.VouchersNavigation

@Composable
fun AppNavHost(
    navController: NavHostController,
    container: AppContainer,
    onOpenMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val back: () -> Unit = { navController.popBackStack() }
    NavHost(navController, startDestination = CalendarRoute, modifier = modifier) {
        composable<CalendarRoute> {
            CalendarNavigation(
                container = container,
                onOpenDay = { navController.navigate(DayRoute(it)) },
                onOpenMenu = onOpenMenu,
                onOpenTester = if (BuildConfig.DEBUG) ({ navController.navigate(TesterRoute) }) else null,
            )
        }
        composable<DayRoute> { entry ->
            DayNavigation(
                container = container,
                day = entry.toRoute<DayRoute>().day,
                onBack = back,
                // Como la barra, pero sin guardar el día: al volver al calendario se ve la grilla.
                onOpenTree = {
                    navController.navigate(TreeRoute) {
                        popUpTo(navController.graph.findStartDestination().id)
                        launchSingleTop = true
                    }
                },
            )
        }
        composable<AlbumRoute> { AlbumNavigation(container, onOpenMenu, onOpenDrawing = { navController.navigate(DrawingRoute(it)) }) }
        composable<DrawingRoute> { entry ->
            DrawingNavigation(container, entry.toRoute<DrawingRoute>().day, onBack = back)
        }
        composable<SettingsRoute> { SettingsNavigation(container, onBack = back) }
        composable<VouchersRoute> { VouchersNavigation(container, onOpenMenu) }
        composable<FoundRoute> { FoundNavigation(container, onOpenMenu) }
        composable<HintGamesRoute> { HintGamesNavigation(container, onOpenMenu) }
        composable<TreeRoute> { TreeNavigation(container, onOpenMenu) }
        composable<GameMenuRoute> {
            GameMenuNavigation(
                container = container,
                onBack = back,
                onPlay = { navController.navigate(PlatformerRoute(it)) },
                onOpenHouse = { navController.navigate(HouseRoute()) },
                onOpenMachine = { navController.navigate(MachineRoute) },
            )
        }
        composable<MachineRoute> {
            MachineNavigation(
                container = container,
                onBack = back,
                onOpenHouse = {
                    navController.navigate(HouseRoute()) { popUpTo<MachineRoute> { inclusive = true } }
                },
            )
        }
        composable<PlatformerRoute> { entry ->
            PlatformerNavigation(
                container = container,
                day = entry.toRoute<PlatformerRoute>().day,
                onBack = back,
                onOpenMachine = {
                    navController.navigate(MachineRoute) { popUpTo<PlatformerRoute> { inclusive = true } }
                },
            )
        }
        composable<HouseRoute> { entry ->
            HouseNavigation(container, entry.toRoute<HouseRoute>().allFurniture, onBack = back)
        }
        if (BuildConfig.DEBUG) {
            composable<TesterRoute> {
                TesterNavigation(
                    container,
                    onBack = { navController.popBackStack() },
                    onOpenGame = { navController.navigate(GameMenuRoute) },
                    onOpenPlatformer = { navController.navigate(PlatformerRoute()) },
                    onOpenHouse = { navController.navigate(HouseRoute(allFurniture = true)) },
                )
            }
        }
    }
}
