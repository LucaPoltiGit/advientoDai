package com.adviento.calendario.ui.screens.day.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Spacing

/** Campo y botón en la misma fila: al enfocar el campo, el botón queda a la vista sobre el teclado. */
@Composable
fun CodeEntryCard(
    code: String,
    wrongCode: Boolean,
    onCodeChanged: (String) -> Unit,
    onCodeSubmitted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier) {
        Text(
            stringResource(R.string.reveal_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(stringResource(R.string.reveal_body), style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            OutlinedTextField(
                value = code,
                onValueChange = onCodeChanged,
                label = { Text(stringResource(R.string.code_label)) },
                singleLine = true,
                isError = wrongCode,
                shape = ButtonShape,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onCodeSubmitted() }),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = onCodeSubmitted,
                enabled = code.isNotBlank(),
                shape = ButtonShape,
                modifier = Modifier
                    .padding(top = Spacing.sm)
                    .heightIn(min = 56.dp),
            ) { Text(stringResource(R.string.code_try)) }
        }
        if (wrongCode) {
            Text(
                stringResource(R.string.feedback_wrong_code),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CodeEntryCardPreview() {
    AdvientoTheme { CodeEntryCard("FARO", true, {}, {}) }
}
