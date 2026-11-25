package com.adviento.calendario.ui.screens.tester.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.ui.screens.tester.DoorStatus
import com.adviento.calendario.ui.screens.tester.TesterDoor
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.DoorShape
import com.adviento.calendario.ui.theme.Spacing

private const val COLUMNS = 6

@Composable
fun TesterDoorGrid(
    doors: List<TesterDoor>,
    selectedDay: Int,
    onDaySelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        doors.chunked(COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                row.forEach { door ->
                    Door(door, door.day == selectedDay, { onDaySelected(door.day) }, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Door(door: TesterDoor, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val (container, content) = doorColors(door.status)
    val description = stringResource(R.string.door_description, door.day, stringResource(door.status.label()))
    val border = when {
        selected -> BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface)
        door.status == DoorStatus.Locked -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        else -> null
    }
    Surface(
        selected = selected,
        onClick = onClick,
        shape = DoorShape,
        color = container,
        contentColor = content,
        border = border,
        modifier = modifier
            .heightIn(min = 64.dp)
            .semantics { contentDescription = description },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text("${door.day}", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun doorColors(status: DoorStatus): Pair<Color, Color> = with(MaterialTheme.colorScheme) {
    when (status) {
        DoorStatus.Locked -> surface to onSurfaceVariant
        DoorStatus.Available -> primary to onPrimary
        DoorStatus.Opened -> primaryContainer to onPrimaryContainer
        DoorStatus.Revealed -> secondaryContainer to onSecondaryContainer
    }
}

internal fun DoorStatus.label(): Int = when (this) {
    DoorStatus.Locked -> R.string.door_locked
    DoorStatus.Available -> R.string.door_available
    DoorStatus.Opened -> R.string.door_opened
    DoorStatus.Revealed -> R.string.door_revealed
}

@Preview(showBackground = true)
@Composable
private fun TesterDoorGridPreview() {
    AdvientoTheme {
        TesterDoorGrid((1..24).map { TesterDoor(it, DoorStatus.entries[it % 4]) }, 3, {})
    }
}
