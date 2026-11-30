package com.adviento.calendario.ui.screens.calendar.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.ui.components.AdventDoor
import com.adviento.calendario.ui.components.CALENDAR_COLUMNS
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.components.labelRes
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.screens.calendar.CalendarDoor
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing


private const val OPEN_MILLIS = 450
private const val FLAP_MAX_DEGREES = 105f

/**
 * Grilla principal. Una puerta disponible levanta su solapa antes de abrir el día;
 * con animaciones reducidas se abre directamente.
 */
@Composable
fun CalendarDoorGrid(
    doors: List<CalendarDoor>,
    onOpenDay: (Int) -> Unit,
    onLockedDoorClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onDoorOpening: () -> Unit = {},
) {
    val reducedMotion = rememberReducedMotion()
    var openingDay by rememberSaveable { mutableStateOf<Int?>(null) }
    val flap = remember { Animatable(0f) }
    val openDay by rememberUpdatedState(onOpenDay)

    LaunchedEffect(openingDay) {
        val day = openingDay ?: return@LaunchedEffect
        flap.snapTo(0f)
        flap.animateTo(1f, tween(OPEN_MILLIS, easing = FastOutSlowInEasing))
        openDay(day)
        openingDay = null
        flap.snapTo(0f)
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        doors.chunked(CALENDAR_COLUMNS).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                row.forEach { door ->
                    val description =
                        stringResource(R.string.door_description, door.day, stringResource(door.status.labelRes()))
                    val onClick = {
                        when {
                            openingDay != null -> Unit
                            door.status == DoorStatus.Locked -> onLockedDoorClick(door.day)
                            door.status == DoorStatus.Available && !reducedMotion -> {
                                onDoorOpening()
                                openingDay = door.day
                            }
                            door.status == DoorStatus.Available -> {
                                onDoorOpening()
                                onOpenDay(door.day)
                            }
                            else -> onOpenDay(door.day)
                        }
                    }
                    val cell = Modifier
                        .weight(1f)
                        .semantics { contentDescription = description }
                    if (door.day == openingDay) {
                        Box(cell) {
                            AdventDoor(door.day, DoorStatus.Opened)
                            AdventDoor(
                                day = door.day,
                                status = DoorStatus.Available,
                                modifier = Modifier.graphicsLayer {
                                    transformOrigin = TransformOrigin(0f, 0.5f)
                                    rotationY = -FLAP_MAX_DEGREES * flap.value
                                    cameraDistance = 12f * density
                                    alpha = 1f - flap.value * 0.6f
                                },
                            )
                        }
                    } else {
                        AdventDoor(door.day, door.status, onClick = onClick, modifier = cell)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CalendarDoorGridPreview() {
    AdvientoTheme {
        CalendarDoorGrid((1..24).map { CalendarDoor(it, DoorStatus.entries[it % 4]) }, {}, {})
    }
}
