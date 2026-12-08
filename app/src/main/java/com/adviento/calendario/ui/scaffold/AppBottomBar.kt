package com.adviento.calendario.ui.scaffold

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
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
                label = { BarLabel(stringResource(destination.label)) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
    }
}

/**
 * Etiqueta en una sola línea: con cinco pestañas, "Calendario" y "Encontrados" no entraban y se
 * partían en dos. Si no entra, achica la letra en vez de cortarla.
 */
@Composable
private fun BarLabel(text: String) {
    val style = LocalTextStyle.current
    val color = LocalContentColor.current
    BasicText(
        text = text,
        style = style.copy(textAlign = TextAlign.Center),
        color = { color },
        maxLines = 1,
        softWrap = false,
        autoSize = TextAutoSize.StepBased(minFontSize = MIN_LABEL_SIZE, maxFontSize = style.fontSize, stepSize = 0.5.sp),
    )
}

private val MIN_LABEL_SIZE = 9.sp

@Preview(showBackground = true)
@Composable
private fun AppBottomBarPreview() {
    AdvientoTheme { AppBottomBar(TopLevelDestination.Album, TopLevelDestination.entries) {} }
}
