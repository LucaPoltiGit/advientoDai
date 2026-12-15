package com.adviento.calendario.ui.theme

import androidx.compose.material3.ColorScheme
import com.adviento.calendario.model.AppTheme

/** Los juegos de colores de la app. [Light] solo aparece con el celular en claro y sin nada elegido. */
enum class ThemeStyle(internal val scheme: ColorScheme, internal val doors: DoorColors, val isDark: Boolean) {
    Light(LightColors, LightDoorColors, isDark = false),
    Dark(DarkColors, DarkDoorColors, isDark = true),
    Colorful(ColorfulColors, ColorfulDoorColors, isDark = false),
}

/** Lo elegido en Ajustes; si nunca se eligió (`null`), se sigue el modo del celular. */
fun AppTheme?.toStyle(systemDark: Boolean): ThemeStyle = when (this) {
    AppTheme.Dark -> ThemeStyle.Dark
    AppTheme.Colorful -> ThemeStyle.Colorful
    null -> if (systemDark) ThemeStyle.Dark else ThemeStyle.Light
}
