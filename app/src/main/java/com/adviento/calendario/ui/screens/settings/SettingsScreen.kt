package com.adviento.calendario.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.AppTheme
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.components.SectionCard
import com.adviento.calendario.ui.components.SwitchRow
import com.adviento.calendario.ui.screens.settings.components.ReminderTimeDialog
import com.adviento.calendario.ui.screens.settings.components.ReminderTimeRow
import com.adviento.calendario.ui.screens.settings.components.ThemePicker
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.AdvientoThemeExtras
import com.adviento.calendario.ui.theme.ButtonShape
import com.adviento.calendario.ui.theme.Spacing

data class SettingsActions(
    val onBack: () -> Unit = {},
    val onThemeSelected: (AppTheme) -> Unit = {},
    val onNotificationsEnabledChanged: (Boolean) -> Unit = {},
    val onReminderTimeChanged: (hour: Int, minute: Int) -> Unit = { _, _ -> },
    val onRequestPermission: () -> Unit = {},
)

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    permissionGranted: Boolean,
    actions: SettingsActions,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        SettingsUiState.Loading -> Unit
        SettingsUiState.StorageError -> MessagePanel(
            stringResource(R.string.storage_error_title),
            stringResource(R.string.storage_error_body),
            modifier,
        )
        is SettingsUiState.Ready -> SettingsContent(uiState, permissionGranted, actions, modifier)
    }
}

@Composable
private fun SettingsContent(
    state: SettingsUiState.Ready,
    permissionGranted: Boolean,
    actions: SettingsActions,
    modifier: Modifier = Modifier,
) {
    var pickingTime by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.sm, end = Spacing.md, top = Spacing.sm, bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = actions.onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
            }
            Text(
                stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Column(Modifier.padding(start = Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            SectionTitle(stringResource(R.string.settings_section_theme))
            // Sin nada elegido se sigue al celular: si está en oscuro, se marca "Oscuro", que es lo que se ve.
            val shown = state.theme ?: AppTheme.Dark.takeIf { AdvientoThemeExtras.style.isDark }
            ThemePicker(shown, actions.onThemeSelected)
            SectionTitle(stringResource(R.string.settings_section_reminders))
            SectionCard {
                SwitchRow(
                    stringResource(R.string.settings_enabled),
                    state.notificationsEnabled,
                    actions.onNotificationsEnabledChanged,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ReminderTimeRow(
                    hour = state.hour,
                    minute = state.minute,
                    enabled = state.notificationsEnabled,
                    onClick = { pickingTime = true },
                )
                Text(
                    stringResource(
                        if (state.notificationsEnabled) R.string.settings_time_body else R.string.settings_disabled_body,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (state.notificationsEnabled && !permissionGranted) {
                SectionCard {
                    Text(stringResource(R.string.settings_blocked), color = MaterialTheme.colorScheme.error)
                    Button(
                        onClick = actions.onRequestPermission,
                        shape = ButtonShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = Spacing.touchTarget),
                    ) { Text(stringResource(R.string.settings_allow)) }
                }
            }
            if (state.saveFailed) {
                Text(stringResource(R.string.feedback_storage), color = MaterialTheme.colorScheme.error)
            }
        }
    }
    if (pickingTime) {
        ReminderTimeDialog(
            initialHour = state.hour,
            initialMinute = state.minute,
            onConfirm = { hour, minute ->
                pickingTime = false
                actions.onReminderTimeChanged(hour, minute)
            },
            onDismiss = { pickingTime = false },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier
            .padding(top = Spacing.sm)
            .semantics { heading() },
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    AdvientoTheme {
        SettingsScreen(
            SettingsUiState.Ready(true, 8, 0, permissionAsked = true, saveFailed = false),
            permissionGranted = false,
            actions = SettingsActions(),
        )
    }
}
