package com.adviento.calendario.ui.screens.tester.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.components.AdventDoor
import com.adviento.calendario.ui.components.labelRes
import com.adviento.calendario.ui.screens.tester.TesterDoor
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing

private const val COLUMNS = 6

@Composable
fun TesterDoorGrid(
    doors: List<TesterDoor>,
    selectedDay: Int,
    onDaySelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        doors.chunked(COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                row.forEach { door ->
                    val description =
                        stringResource(R.string.door_description, door.day, stringResource(door.status.labelRes()))
                    AdventDoor(
                        day = door.day,
                        status = door.status,
                        selected = door.day == selectedDay,
                        onClick = { onDaySelected(door.day) },
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = description },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TesterDoorGridPreview() {
    AdvientoTheme {
        TesterDoorGrid((1..24).map { TesterDoor(it, DoorStatus.entries[it % 4]) }, 3, {})
    }
}
