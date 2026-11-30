package com.adviento.calendario.ui.screens.day.components.hint

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Fraunces
import com.adviento.calendario.ui.theme.Spacing

/** La adivinanza en verso; la pista extra se pide con un botón. El escondite nunca se muestra. */
@Composable
fun RiddleContent(riddle: DayHint.Riddle, extraShown: Boolean, onExtraRequested: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Text(
            riddle.verses,
            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = Fraunces, fontWeight = FontWeight.Normal),
        )
        if (extraShown) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                Text(
                    stringResource(R.string.hint_riddle_extra_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(riddle.extraHint, style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            OutlinedButton(onClick = onExtraRequested, shape = ButtonShape) {
                Text(stringResource(R.string.hint_riddle_extra_button))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RiddleContentPreview() {
    AdvientoTheme {
        RiddleContent(
            DayHint.Riddle("Somos gemelas de tela\nque nunca andan por su cuenta,", "Donde guardás las medias.", "Cajón"),
            extraShown = false,
            onExtraRequested = {},
        )
    }
}
