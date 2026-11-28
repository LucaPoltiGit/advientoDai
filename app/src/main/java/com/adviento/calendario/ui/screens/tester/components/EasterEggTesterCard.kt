package com.adviento.calendario.ui.screens.tester.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EasterEggTesterCard(
    current: EasterEggId?,
    onShow: (EasterEggId) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier) {
        Text(
            stringResource(R.string.tester_eggs_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            stringResource(R.string.tester_eggs_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            EasterEggId.sessionEggs.forEach { egg ->
                FilterChip(
                    selected = egg == current,
                    onClick = { onShow(egg) },
                    label = { Text(stringResource(egg.testerLabel())) },
                )
            }
        }
        TextButton(onClick = onReset) {
            Text(stringResource(R.string.tester_eggs_reset), color = MaterialTheme.colorScheme.secondary)
        }
    }
}

private fun EasterEggId.testerLabel(): Int = when (this) {
    EasterEggId.BlackCat -> R.string.egg_black_cat_name
    EasterEggId.Pigeon -> R.string.egg_pigeon_name
    EasterEggId.Wire -> R.string.egg_wire_name
    EasterEggId.Roma -> R.string.egg_roma_name
    EasterEggId.Uiiai -> R.string.egg_uiiai_name
    EasterEggId.Granny -> R.string.egg_granny_name
    EasterEggId.Cockroach -> R.string.egg_cockroach_name
    EasterEggId.SadCat -> R.string.egg_sadcat_name
    EasterEggId.Alexa -> R.string.egg_alexa_name
    EasterEggId.ImpatientDoor -> R.string.egg_door_name
}

@Preview(showBackground = true)
@Composable
private fun EasterEggTesterCardPreview() {
    AdvientoTheme { EasterEggTesterCard(EasterEggId.Roma, {}, {}) }
}
