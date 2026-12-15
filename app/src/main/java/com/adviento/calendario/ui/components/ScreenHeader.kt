package com.adviento.calendario.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

/** Encabezado de las pantallas principales: botón del menú, guirnalda, título y una línea de contexto. */
@Composable
fun ScreenHeader(title: String, subtitle: String, onOpenMenu: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MenuButton(onOpenMenu, Modifier.offset(x = -MENU_BUTTON_INSET))
            Garland(Modifier.width(132.dp), swags = 3)
        }
        Text(title, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Lo que le sobra al botón a cada lado del ícono: así el ícono queda alineado con el título. */
internal val MENU_BUTTON_INSET = 12.dp

@Preview(showBackground = true)
@Composable
private fun ScreenHeaderPreview() {
    AdvientoTheme { ScreenHeader("Vales", "3 disponibles", onOpenMenu = {}) }
}
