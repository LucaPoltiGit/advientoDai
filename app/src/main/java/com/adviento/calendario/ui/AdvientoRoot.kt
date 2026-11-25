package com.adviento.calendario.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.adviento.calendario.AppContainer
import com.adviento.calendario.ui.navigation.AppNavHost
import com.adviento.calendario.ui.scaffold.AppScaffold
import com.adviento.calendario.ui.theme.AdvientoTheme

@Composable
fun AdvientoRoot(container: AppContainer) {
    AdvientoTheme {
        val navController = rememberNavController()
        AppScaffold { modifier -> AppNavHost(navController, container, modifier) }
    }
}
