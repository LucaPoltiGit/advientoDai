package com.adviento.calendario.ui.eastereggs.eggs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.adviento.calendario.R
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.theme.EggPalette

private const val WHITE_KEYS = 8
private val MAX_WIDTH = 300.dp
private val KEY_HEIGHT = 104.dp
private val CASE_TOP = 14.dp
private val CASE_SIDE = 8.dp

/** Lugar de cada tecla en la octava: semitono y, para las negras, sobre qué blanca cae (por la izquierda). */
private val WHITE_SEMITONES = listOf(0, 2, 4, 5, 7, 9, 11, 12)
private val BLACK_KEYS = listOf(1 to 1, 3 to 2, 6 to 4, 8 to 5, 10 to 6)

/** Un piano chiquito de una octava (do a do, con los sostenidos). Cada tecla suena al apoyarla. */
@Composable
fun PianoEgg(onSound: (SoundEffect) -> Unit, onFound: () -> Unit, modifier: Modifier = Modifier) {
    val sound by rememberUpdatedState(onSound)
    val found by rememberUpdatedState(onFound)
    val notes = stringArrayResource(R.array.egg_piano_notes)
    var played by remember { mutableStateOf(false) }
    val play: (Int) -> Unit = { semitone ->
        sound(SoundEffect.pianoKeys[semitone])
        if (!played) {
            played = true
            found()
        }
    }
    BoxWithConstraints(modifier) {
        val width = min(maxWidth - 8.dp, MAX_WIDTH)
        val keyWidth = (width - CASE_SIDE * 2) / WHITE_KEYS
        Box(
            Modifier
                .size(width = width, height = KEY_HEIGHT + CASE_TOP + CASE_SIDE)
                .background(
                    Brush.verticalGradient(listOf(EggPalette.pianoBodyShine, EggPalette.pianoBody)),
                    RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
                )
                .padding(start = CASE_SIDE, end = CASE_SIDE, top = CASE_TOP, bottom = CASE_SIDE),
        ) {
            // Fieltro rojo sobre las teclas, como los pianos de verdad.
            Box(
                Modifier
                    .offset(y = (-4).dp)
                    .size(width = keyWidth * WHITE_KEYS, height = 4.dp)
                    .background(EggPalette.pianoFelt),
            )
            WHITE_SEMITONES.forEachIndexed { index, semitone ->
                PianoKey(
                    label = notes[semitone],
                    black = false,
                    onPress = { play(semitone) },
                    modifier = Modifier
                        .offset(x = keyWidth * index)
                        .size(width = keyWidth, height = KEY_HEIGHT),
                )
            }
            val blackWidth = keyWidth * 0.62f
            BLACK_KEYS.forEach { (semitone, after) ->
                PianoKey(
                    label = notes[semitone],
                    black = true,
                    onPress = { play(semitone) },
                    modifier = Modifier
                        .offset(x = keyWidth * after - blackWidth / 2)
                        .size(width = blackWidth, height = KEY_HEIGHT * 0.6f),
                )
            }
        }
    }
}

@Composable
private fun PianoKey(label: String, black: Boolean, onPress: () -> Unit, modifier: Modifier = Modifier) {
    var pressed by remember { mutableStateOf(false) }
    val press by rememberUpdatedState(onPress)
    val shape = RoundedCornerShape(bottomStart = keyCorner(black), bottomEnd = keyCorner(black))
    val color = when {
        black && pressed -> EggPalette.pianoBlackPressed
        black -> EggPalette.pianoBlack
        pressed -> EggPalette.pianoWhitePressed
        else -> EggPalette.pianoWhite
    }
    val pianoLabel = stringResource(R.string.egg_piano_key, label)
    Box(
        modifier
            .background(color, shape)
            .border(1.dp, EggPalette.pianoGap, shape)
            .semantics {
                contentDescription = pianoLabel
                role = Role.Button
                onClick {
                    press()
                    true
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        press()
                        tryAwaitRelease()
                        pressed = false
                    },
                )
            },
    )
}

private fun keyCorner(black: Boolean): Dp = if (black) 3.dp else 5.dp
