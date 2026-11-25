package com.adviento.calendario.ui.screens.tester.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.components.AdventDoor
import com.adviento.calendario.ui.components.labelRes
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

/** Explica cómo se ve cada estado, con una cajita en miniatura. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DoorLegend(modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        DoorStatus.entries.forEach { status ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                // Día 1 siempre usa papel rojo: así el estado es lo único que cambia entre muestras.
                AdventDoor(day = 1, status = status, showNumber = false, modifier = Modifier.size(24.dp))
                Text(
                    stringResource(status.labelRes()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DoorLegendPreview() {
    AdvientoTheme { DoorLegend() }
}
