package com.adviento.calendario.ui.screens.found.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.adviento.calendario.R
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.AdventDoor
import com.adviento.calendario.ui.components.CelebrationOverlay
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.eastereggs.DiscoOverlay
import com.adviento.calendario.ui.eastereggs.MoodLightOverlay
import com.adviento.calendario.ui.eastereggs.EasterEggStage
import com.adviento.calendario.ui.eastereggs.EggEffects
import com.adviento.calendario.ui.eastereggs.RainOverlay
import com.adviento.calendario.ui.eastereggs.UiiaiParty
import com.adviento.calendario.ui.eastereggs.WhiteFlash
import com.adviento.calendario.ui.eastereggs.partyColor
import com.adviento.calendario.ui.eastereggs.texts
import com.adviento.calendario.ui.theme.OverlayColors
import com.adviento.calendario.ui.theme.EggPalette
import com.adviento.calendario.ui.theme.Spacing

/**
 * Mini pantalla con un easter egg ya encontrado: se juega igual que en el calendario, pero aislado.
 * Destello, lluvia y fiesta quedan dentro del marco, y nada se vuelve a guardar.
 */
@Composable
fun EggSimulatorDialog(
    egg: EasterEggId,
    playClip: ClipPlayer,
    onSound: (SoundEffect) -> Unit,
    onDismiss: () -> Unit,
) {
    var round by remember { mutableIntStateOf(0) }
    val name = stringResource(egg.texts().name)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .background(EggPalette.phoneScrim)
                .clickable(interactionSource = null, indication = null, onClick = onDismiss)
                .padding(Spacing.lg),
            contentAlignment = Alignment.Center,
        ) {
            val phoneWidth = min(maxWidth, MAX_PHONE_WIDTH)
            val phoneHeight = min(maxHeight - CONTROLS_HEIGHT, phoneWidth * PHONE_RATIO)
            Column(
                // Tocar el celular o los botones no cierra el diálogo.
                modifier = Modifier.clickable(interactionSource = null, indication = null) {},
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Box(
                    Modifier
                        .width(phoneWidth)
                        .height(phoneHeight)
                        .clip(RoundedCornerShape(PHONE_CORNER))
                        .background(EggPalette.phoneBezel)
                        .border(2.dp, EggPalette.phoneBezelEdge, RoundedCornerShape(PHONE_CORNER))
                        .padding(BEZEL),
                ) {
                    key(round) {
                        MiniScreen(
                            egg = egg,
                            playClip = playClip,
                            onSound = onSound,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(PHONE_CORNER - BEZEL)),
                            description = stringResource(R.string.found_simulator_description, name),
                        )
                    }
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = Spacing.xs)
                            .size(width = 54.dp, height = 6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(EggPalette.phoneBezel),
                    )
                }
                Text(name, style = MaterialTheme.typography.titleLarge, color = OverlayColors.onScrim)
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    OutlinedButton(onClick = { round++ }, modifier = Modifier.heightIn(min = Spacing.touchTarget)) {
                        Text(stringResource(R.string.found_simulator_replay), color = OverlayColors.onScrim)
                    }
                    Button(onClick = onDismiss, modifier = Modifier.heightIn(min = Spacing.touchTarget)) {
                        Text(stringResource(R.string.found_simulator_close))
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniScreen(
    egg: EasterEggId,
    playClip: ClipPlayer,
    onSound: (SoundEffect) -> Unit,
    description: String,
    modifier: Modifier = Modifier,
) {
    var party by remember { mutableStateOf(false) }
    var flashes by remember { mutableIntStateOf(0) }
    var rain by remember { mutableStateOf(false) }
    var disco by remember { mutableStateOf(false) }
    var confetti by remember { mutableIntStateOf(0) }
    var moodLight by remember { mutableStateOf(false) }
    var uiiaiActivated by remember { mutableStateOf(false) }
    Box(
        modifier
            .background(MaterialTheme.colorScheme.background)
            .background(if (party) partyColor() else Color.Transparent)
            .semantics { contentDescription = description },
    ) {
        Column(Modifier.fillMaxSize()) {
            if (egg == EasterEggId.ImpatientDoor) {
                ImpatientDoorDemo(onSound, Modifier.weight(1f).fillMaxWidth())
            } else {
                MiniDoorGrid(Modifier.padding(Spacing.md).alpha(if (party) 0.4f else 1f))
                Spacer(Modifier.weight(1f))
                EasterEggStage(
                    egg = egg,
                    partyActive = party,
                    uiiaiActivated = uiiaiActivated,
                    onUiiaiActivated = { uiiaiActivated = true },
                    effects = EggEffects(
                        playClip = playClip,
                        onSound = onSound,
                        onFlash = { flashes++ },
                        onRainChange = { rain = it },
                        onPartyStart = { party = true },
                        onDiscoChange = { disco = it },
                        onConfetti = { confetti++ },
                        onMoodLightChange = { moodLight = it },
                    ),
                    onFound = {},
                )
            }
        }
        RainOverlay(rain)
        DiscoOverlay(disco)
        MoodLightOverlay(moodLight)
        if (confetti > 0) key(confetti) { CelebrationOverlay(onFinished = { confetti = 0 }) }
        if (party) UiiaiParty(playClip, onFinished = { party = false })
        if (flashes > 0) WhiteFlash(flashes)
    }
}

/** Unas cajitas de fondo para que se sienta el calendario. */
@Composable
private fun MiniDoorGrid(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        for (row in 0 until 2) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                for (column in 0 until 4) {
                    val day = row * 4 + column + 1
                    AdventDoor(day = day, status = DoorStatus.Revealed, modifier = Modifier.weight(1f).aspectRatio(1f))
                }
            }
        }
    }
}

private val MAX_PHONE_WIDTH = 340.dp
private const val PHONE_RATIO = 1.55f
private val CONTROLS_HEIGHT = 120.dp
private val PHONE_CORNER = 34.dp
private val BEZEL = 10.dp
