package com.adviento.calendario.ui.screens.platformer.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.domain.platformer.Pose
import com.adviento.calendario.domain.platformer.levels.PlatformerLevels
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.theme.PlatformerColors
import com.adviento.calendario.ui.theme.Spacing
import com.adviento.calendario.ui.components.game16.CharacterArt
import com.adviento.calendario.ui.components.game16.drawCharacter

/**
 * "¿Con quién jugás?": arriba, el nivel (en la de prueba se puede elegir cualquiera); abajo, los 4
 * personajes quietos, respirando. Tocar uno empieza el nivel.
 */
@Composable
fun CharacterPicker(
    art: Map<PlatformerCharacter, CharacterArt>,
    selectedDay: Int?,
    chooseLevel: Boolean,
    onSelectDay: (Int?) -> Unit,
    onPick: (PlatformerCharacter) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduced = rememberReducedMotion()
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(reduced) {
        if (reduced) return@LaunchedEffect
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time = (it - start) / 1_000_000_000f }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PlatformerColors.sky)
            .padding(Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            stringResource(R.string.platformer_pick_title),
            style = MaterialTheme.typography.headlineMedium,
            color = PlatformerColors.ink,
        )
        if (chooseLevel) {
            LevelChooser(selectedDay, onSelectDay, Modifier.padding(top = Spacing.sm))
        } else if (selectedDay != null) {
            Text(
                stringResource(R.string.game_level_title, selectedDay),
                style = MaterialTheme.typography.titleMedium,
                color = PlatformerColors.ink,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.CenterHorizontally),
        ) {
            for (character in PlatformerCharacter.entries) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 150.dp)
                        .weight(1f)
                        .border(3.dp, PlatformerColors.ink, RoundedCornerShape(12.dp))
                        .background(PlatformerColors.controlFill, RoundedCornerShape(12.dp))
                        .clickable { onPick(character) }
                        .padding(Spacing.sm),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.fillMaxWidth().height(150.dp)) {
                        art[character]?.let { characterArt ->
                            Canvas(Modifier.fillMaxSize()) {
                                // Todos a la misma escala que en el juego: los gatos se ven chiquitos.
                                val unit = size.height / 2.1f
                                drawCharacter(
                                    characterArt, character, Pose.Idle, time, 0f,
                                    centerX = size.width / 2, bottomY = size.height, unit = unit, facingRight = true,
                                )
                            }
                        }
                    }
                    Text(
                        character.displayName(),
                        style = MaterialTheme.typography.titleMedium,
                        color = PlatformerColors.ink,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        TextButton(onClick = onExit) {
            Text(stringResource(R.string.platformer_exit), color = PlatformerColors.ink)
        }
    }
}

/** Fila de niveles: "Prueba" y del 16 al 24. */
@Composable
private fun LevelChooser(selectedDay: Int?, onSelectDay: (Int?) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.platformer_level), style = MaterialTheme.typography.titleSmall, color = PlatformerColors.ink)
        val options = listOf<Int?>(null) + PlatformerLevels.days.toList()
        for (day in options) {
            val selected = day == selectedDay
            val label = day?.toString() ?: stringResource(R.string.platformer_level_test)
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .background(
                        if (selected) PlatformerColors.controlPressed else PlatformerColors.controlFill,
                        RoundedCornerShape(50),
                    )
                    .border(if (selected) 3.dp else 1.dp, PlatformerColors.ink, RoundedCornerShape(50))
                    .selectable(selected = selected, role = Role.RadioButton) { onSelectDay(day) }
                    .padding(horizontal = Spacing.sm),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = PlatformerColors.ink)
            }
        }
    }
}

@Composable
fun PlatformerCharacter.displayName(): String = stringResource(
    when (this) {
        PlatformerCharacter.Dai -> R.string.platformer_character_dai
        PlatformerCharacter.Luca -> R.string.platformer_character_luca
        PlatformerCharacter.Pistacho -> R.string.platformer_character_pistacho
        PlatformerCharacter.Almendra -> R.string.platformer_character_almendra
    },
)
