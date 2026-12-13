package com.adviento.calendario.ui.screens.house.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.model.house.RoomId
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

/** Los cinco ambientes de la casa. */
@Composable
fun RoomTabs(current: RoomId, onSelect: (RoomId) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (room in RoomId.entries) {
            FilterChip(
                selected = room == current,
                onClick = { onSelect(room) },
                label = { Text(stringResource(room.label)) },
            )
        }
    }
}

@Preview
@Composable
private fun RoomTabsPreview() {
    AdvientoTheme { RoomTabs(RoomId.Living, {}) }
}
