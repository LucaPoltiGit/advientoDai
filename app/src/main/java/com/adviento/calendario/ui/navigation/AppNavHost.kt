package com.adviento.calendario.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.adviento.calendario.AppContainer
import com.adviento.calendario.BuildConfig
import com.adviento.calendario.ui.screens.comingsoon.ComingSoonNavigation
import com.adviento.calendario.ui.screens.tester.TesterNavigation

@Composable
fun AppNavHost(
    navController: NavHostController,
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val start: Any = if (BuildConfig.DEBUG) TesterRoute else ComingSoonRoute
    NavHost(navController, startDestination = start, modifier = modifier) {
        composable<ComingSoonRoute> { ComingSoonNavigation() }
        if (BuildConfig.DEBUG) {
            composable<TesterRoute> { TesterNavigation(container) }
        }
    }
}
