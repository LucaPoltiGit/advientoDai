package com.adviento.calendario.ui.screens.house.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing
import com.adviento.calendario.ui.components.game16.label

/** Lo que se puede hacer con el mueble elegido. */
@Composable
fun SelectionBar(
    kind: FurnitureKind,
    onRotate: () -> Unit,
    onStore: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier, shape = MaterialTheme.shapes.medium, tonalElevation = 3.dp, shadowElevation = 4.dp) {
        Row(
            Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(kind.label), style = MaterialTheme.typography.titleSmall)
            Button(onClick = onRotate, enabled = kind.facings.size > 1) { Text(stringResource(R.string.house_rotate)) }
            OutlinedButton(onClick = onStore) { Text(stringResource(R.string.house_store)) }
            TextButton(onClick = onDone) { Text(stringResource(R.string.house_done)) }
        }
    }
}

@Preview
@Composable
private fun SelectionBarPreview() {
    AdvientoTheme { SelectionBar(FurnitureKind.Bed, {}, {}, {}) }
}
