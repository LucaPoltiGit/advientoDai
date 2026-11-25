package com.adviento.calendario.ui.screens.day.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.theme.AdvientoTheme

@Composable
fun HintCard(hint: String, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        Text(
            stringResource(R.string.label_hint),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(hint, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun HintCardPreview() {
    AdvientoTheme { HintCard("Se esconde al lado de una lámpara.") }
}
