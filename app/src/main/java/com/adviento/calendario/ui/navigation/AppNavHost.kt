package com.adviento.calendario.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import com.adviento.calendario.ui.screens.tester.TesterNavigation
import com.adviento.calendario.ui.screens.vouchers.VouchersNavigation

@Composable
fun AppNavHost(
    navController: NavHostController,
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val back: () -> Unit = { navController.popBackStack() }
    NavHost(navController, startDestination = CalendarRoute, modifier = modifier) {
        composable<CalendarRoute> {
            CalendarNavigation(
                container = container,
                onOpenDay = { navController.navigate(DayRoute(it)) },
                onOpenSettings = { navController.navigate(SettingsRoute) },
                onOpenTester = if (BuildConfig.DEBUG) ({ navController.navigate(TesterRoute) }) else null,
            )
        }
        composable<DayRoute> { entry -> DayNavigation(container, entry.toRoute<DayRoute>().day, onBack = back) }
        composable<AlbumRoute> { AlbumNavigation(container, onOpenDrawing = { navController.navigate(DrawingRoute(it)) }) }
        composable<DrawingRoute> { entry ->
            DrawingNavigation(container, entry.toRoute<DrawingRoute>().day, onBack = back)
        }
        composable<SettingsRoute> { SettingsNavigation(container, onBack = back) }
        composable<VouchersRoute> { VouchersNavigation(container) }
        composable<FoundRoute> { FoundNavigation(container) }
        if (BuildConfig.DEBUG) {
            composable<TesterRoute> { TesterNavigation(container, onBack = { navController.popBackStack() }) }
        }
    }
}
