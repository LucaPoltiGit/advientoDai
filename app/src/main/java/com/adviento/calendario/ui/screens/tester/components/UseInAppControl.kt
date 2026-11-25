package com.adviento.calendario.ui.screens.tester.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.components.SwitchRow
import com.adviento.calendario.ui.theme.AdvientoTheme

@Composable
fun UseInAppControl(useInApp: Boolean, onUseInAppChanged: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        SwitchRow(stringResource(R.string.tester_use_in_app), useInApp, onUseInAppChanged)
        Text(
            stringResource(R.string.tester_use_in_app_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun UseInAppControlPreview() {
    AdvientoTheme { UseInAppControl(true, {}) }
}
