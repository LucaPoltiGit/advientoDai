package com.adviento.calendario.ui.screens.tester.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.core.constants.FIRST_DAY
import com.adviento.calendario.core.constants.LAST_DAY
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.components.SwitchRow
import com.adviento.calendario.ui.theme.AdvientoTheme
import kotlin.math.roundToInt

@Composable
fun SimulatedDayControl(
    simulatedDay: Int?,
    onSimulatedDayChanged: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier) {
        SwitchRow(
            label = stringResource(R.string.tester_simulate),
            checked = simulatedDay != null,
            onCheckedChange = { onSimulatedDayChanged(if (it) FIRST_DAY else null) },
        )
        if (simulatedDay == null) {
            Text(
                stringResource(R.string.tester_real_date),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            var position by remember(simulatedDay) { mutableFloatStateOf(simulatedDay.toFloat()) }
            val label = stringResource(R.string.tester_simulated_day, position.roundToInt())
            val description = stringResource(R.string.tester_simulate)
            Text(label, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Slider(
                value = position,
                onValueChange = { position = it },
                onValueChangeFinished = { onSimulatedDayChanged(position.roundToInt()) },
                valueRange = FIRST_DAY.toFloat()..LAST_DAY.toFloat(),
                steps = LAST_DAY - FIRST_DAY - 1,
                colors = SliderDefaults.colors(
                    activeTickColor = MaterialTheme.colorScheme.tertiary,
                    inactiveTickColor = MaterialTheme.colorScheme.outline,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                ),
                modifier = Modifier.semantics {
                    contentDescription = description
                    stateDescription = label
                },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SimulatedDayControlPreview() {
    AdvientoTheme { SimulatedDayControl(12, {}) }
}
