package com.adviento.calendario.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

@Composable
fun AdvientoTheme(
    style: ThemeStyle = if (isSystemInDarkTheme()) ThemeStyle.Dark else ThemeStyle.Light,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalThemeStyle provides style) {
        MaterialTheme(
            colorScheme = style.scheme,
            typography = AdvientoTypography,
            shapes = AdvientoShapes,
            content = content,
        )
    }
}

private val LocalThemeStyle = staticCompositionLocalOf { ThemeStyle.Light }

/** Acceso a los colores propios del calendario que Material no cubre. */
object AdvientoThemeExtras {
    val doorColors: DoorColors
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeStyle.current.doors

    /** El tema que se está viendo. */
    val style: ThemeStyle
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeStyle.current
}
