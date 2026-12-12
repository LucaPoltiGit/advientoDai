package com.adviento.calendario.ui.screens.platformer.components

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type

/**
 * Teclado (para probar en el emulador desde la compu): flechas para caminar, flecha arriba para
 * saltar y espacio para golpear. Cada tecla avisa al apretar y al soltar, como los botones.
 */
@Composable
fun Modifier.keyboardControls(
    onLeft: (Boolean) -> Unit,
    onRight: (Boolean) -> Unit,
    onJump: (Boolean) -> Unit,
    onAttack: (Boolean) -> Unit,
): Modifier {
    val focus = remember { FocusRequester() }
    val left by rememberUpdatedState(onLeft)
    val right by rememberUpdatedState(onRight)
    val jump by rememberUpdatedState(onJump)
    val attack by rememberUpdatedState(onAttack)
    LaunchedEffect(Unit) { focus.requestFocus() }
    return this
        .focusRequester(focus)
        .focusable()
        .onKeyEvent { event ->
            val down = when (event.type) {
                KeyEventType.KeyDown -> true
                KeyEventType.KeyUp -> false
                else -> return@onKeyEvent false
            }
            when (event.key) {
                Key.DirectionLeft, Key.A -> left(down)
                Key.DirectionRight, Key.D -> right(down)
                Key.DirectionUp, Key.W -> jump(down)
                Key.Spacebar -> attack(down)
                else -> return@onKeyEvent false
            }
            true
        }
}
