package com.adviento.calendario.ui.screens.found.components

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.eastereggs.ImpatienceDetector
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.AdventDoor
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.eastereggs.EggBubble
import com.adviento.calendario.ui.theme.Spacing
import kotlinx.coroutines.launch

/** Una puerta cerrada: toc-toc con cada toque y, con tres seguidos, una frase de "paciencia". */
@Composable
fun ImpatientDoorDemo(onSound: (SoundEffect) -> Unit, modifier: Modifier = Modifier) {
    val detector = remember { ImpatienceDetector() }
    val phrases = stringArrayResource(R.array.impatient_phrases)
    var phrase by remember { mutableStateOf<Int?>(null) }
    var times by remember { mutableIntStateOf(0) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val reduced = rememberReducedMotion()
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.CenterVertically)) {
        phrase?.let { EggBubble(phrases[it % phrases.size]) }
        AdventDoor(
            day = DEMO_DAY,
            status = DoorStatus.Locked,
            modifier = Modifier.size(120.dp).graphicsLayer { translationX = shake.value },
            onClick = {
                if (detector.register(DEMO_DAY, SystemClock.uptimeMillis())) {
                    onSound(SoundEffect.Boing)
                    phrase = times++
                } else {
                    onSound(SoundEffect.LockedKnock)
                }
                if (!reduced) {
                    scope.launch {
                        shake.animateTo(0f, keyframes { durationMillis = 300; -14f at 60; 12f at 130; -6f at 200; 0f at 300 })
                    }
                }
            },
        )
        Text(
            stringResource(R.string.found_simulator_door_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private const val DEMO_DAY = 24
