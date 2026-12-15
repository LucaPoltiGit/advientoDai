package com.adviento.calendario.ui.screens.settings.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.model.AppTheme
import com.adviento.calendario.ui.components.Garland
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.AdvientoThemeExtras
import com.adviento.calendario.ui.theme.DoorShape
import com.adviento.calendario.ui.theme.Spacing
import com.adviento.calendario.ui.theme.toStyle

/** Elegir los colores de la app: cada opción es un calendario en miniatura pintado con los suyos. */
@Composable
fun ThemePicker(selected: AppTheme?, onSelect: (AppTheme) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        AppTheme.entries.forEach { theme ->
            ThemeOption(theme, theme == selected, onClick = { onSelect(theme) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ThemeOption(theme: AppTheme, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val border = if (selected) {
        BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }
    AdvientoTheme(theme.toStyle(systemDark = false)) {
        Surface(
            modifier = modifier
                .clip(MaterialTheme.shapes.medium)
                .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.background,
            border = border,
        ) {
            Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Garland(swags = 3)
                MiniDoors()
                Text(
                    stringResource(theme.label()),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun MiniDoors() {
    val doors = AdvientoThemeExtras.doorColors
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        listOf(doors.red, doors.green, doors.paper).forEach { color ->
            Box(
                Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(DoorShape)
                    .background(color),
            )
        }
    }
}

private fun AppTheme.label(): Int = when (this) {
    AppTheme.Dark -> R.string.settings_theme_dark
    AppTheme.Colorful -> R.string.settings_theme_colorful
}

@Preview(showBackground = true)
@Composable
private fun ThemePickerPreview() {
    AdvientoTheme { ThemePicker(AppTheme.Colorful, onSelect = {}) }
}
