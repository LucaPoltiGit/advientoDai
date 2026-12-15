package com.adviento.calendario.ui.scaffold

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.Garland
import com.adviento.calendario.ui.navigation.TopLevelDestination
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Spacing

/** El menú hamburguesa: los destinos que no están en la barra inferior. */
@Composable
fun AppMenu(
    current: TopLevelDestination?,
    destinations: List<TopLevelDestination>,
    modifier: Modifier = Modifier,
    onSelect: (TopLevelDestination) -> Unit,
) {
    ModalDrawerSheet(
        modifier = modifier.width(MENU_WIDTH),
        drawerShape = MaterialTheme.shapes.large,
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Garland(Modifier.width(GARLAND_WIDTH), swags = 3)
            Text(
                stringResource(R.string.menu_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(bottom = Spacing.sm)
                    .semantics { heading() },
            )
            destinations.forEach { destination ->
                NavigationDrawerItem(
                    label = { Text(stringResource(destination.label)) },
                    icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                    selected = destination == current,
                    onClick = { onSelect(destination) },
                    shape = ButtonShape,
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.primary,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurface,
                    ),
                )
            }
        }
    }
}

private val MENU_WIDTH = 288.dp
private val GARLAND_WIDTH = 132.dp

@Preview(showBackground = true)
@Composable
private fun AppMenuPreview() {
    AdvientoTheme { AppMenu(TopLevelDestination.Found, TopLevelDestination.inMenu(gameVisible = true)) {} }
}
