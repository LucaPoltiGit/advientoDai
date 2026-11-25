package com.adviento.calendario.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.adviento.calendario.AppContainer
import com.adviento.calendario.BuildConfig
import com.adviento.calendario.ui.screens.calendar.CalendarNavigation
import com.adviento.calendario.ui.screens.day.DayNavigation
import com.adviento.calendario.ui.screens.tester.TesterNavigation

@Composable
fun AppNavHost(
    navController: NavHostController,
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    NavHost(navController, startDestination = CalendarRoute, modifier = modifier) {
        composable<CalendarRoute> {
            CalendarNavigation(
                container = container,
                onOpenDay = { navController.navigate(DayRoute(it)) },
                onOpenTester = if (BuildConfig.DEBUG) ({ navController.navigate(TesterRoute) }) else null,
            )
        }
        composable<DayRoute> { entry ->
            DayNavigation(container, entry.toRoute<DayRoute>().day, onBack = { navController.popBackStack() })
        }
        if (BuildConfig.DEBUG) {
            composable<TesterRoute> { TesterNavigation(container) }
        }
    }
}
