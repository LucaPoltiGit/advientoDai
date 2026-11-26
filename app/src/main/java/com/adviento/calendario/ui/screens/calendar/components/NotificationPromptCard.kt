package com.adviento.calendario.ui.screens.calendar.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
fun NotificationPromptCard(onEnable: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        Text(
            stringResource(R.string.notification_prompt_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(stringResource(R.string.notification_prompt_body), style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Button(
                onClick = onEnable,
                shape = ButtonShape,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Spacing.touchTarget),
            ) { Text(stringResource(R.string.notification_prompt_enable)) }
            TextButton(onClick = onDismiss, shape = ButtonShape, modifier = Modifier.heightIn(min = Spacing.touchTarget)) {
                Text(stringResource(R.string.notification_prompt_dismiss))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationPromptCardPreview() {
    AdvientoTheme { NotificationPromptCard({}, {}) }
}
