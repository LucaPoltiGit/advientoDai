package com.adviento.calendario.ui.eastereggs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role

/** Toque sin ripple: los personajes reaccionan con su propia animación. */
@Composable
fun Modifier.eggClickable(label: String, onClick: () -> Unit): Modifier = clickable(
    interactionSource = remember { MutableInteractionSource() },
    indication = null,
    role = Role.Button,
    onClickLabel = label,
    onClick = onClick,
)
