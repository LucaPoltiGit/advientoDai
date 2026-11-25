package com.adviento.calendario.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

@Composable
fun AdvientoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalDoorColors provides if (darkTheme) DarkDoorColors else LightDoorColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AdvientoTypography,
            shapes = AdvientoShapes,
            content = content,
        )
    }
}

/** Acceso a los colores propios del calendario que Material no cubre. */
object AdvientoThemeExtras {
    val doorColors: DoorColors
        @Composable
        @ReadOnlyComposable
        get() = LocalDoorColors.current
}
