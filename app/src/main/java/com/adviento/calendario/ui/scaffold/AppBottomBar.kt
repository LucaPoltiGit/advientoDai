package com.adviento.calendario.ui.scaffold

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.ui.navigation.TopLevelDestination
import com.adviento.calendario.ui.theme.AdvientoTheme

@Composable
fun AppBottomBar(
    current: TopLevelDestination,
    destinations: List<TopLevelDestination>,
    modifier: Modifier = Modifier,
    onSelect: (TopLevelDestination) -> Unit,
) {
    NavigationBar(modifier = modifier, containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
        destinations.forEach { destination ->
            NavigationBarItem(
                selected = destination == current,
                onClick = { if (destination != current) onSelect(destination) },
                icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                label = { Text(stringResource(destination.label)) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppBottomBarPreview() {
    AdvientoTheme { AppBottomBar(TopLevelDestination.Album, TopLevelDestination.entries) {} }
}
