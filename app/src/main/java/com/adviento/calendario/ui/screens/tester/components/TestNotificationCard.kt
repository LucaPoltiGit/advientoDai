package com.adviento.calendario.ui.screens.tester.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Spacing

@Composable
fun TestNotificationCard(onTest: () -> Unit, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        OutlinedButton(
            onClick = onTest,
            shape = ButtonShape,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Spacing.touchTarget),
        ) { Text(stringResource(R.string.tester_test_notification)) }
        Text(
            stringResource(R.string.tester_test_notification_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TestNotificationCardPreview() {
    AdvientoTheme { TestNotificationCard({}) }
}
