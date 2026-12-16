package com.adviento.calendario.ui.screens.platformer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.ui.components.game16.FurnitureView
import com.adviento.calendario.ui.components.game16.label
import com.adviento.calendario.ui.components.game16.rememberHouseArt
import com.adviento.calendario.R
import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.domain.platformer.PlatformerSnapshot
import com.adviento.calendario.domain.platformer.coinsCollected
import com.adviento.calendario.domain.platformer.levels.PlatformerLevels
import com.adviento.calendario.domain.platformer.PlatformerTuning
import com.adviento.calendario.domain.platformer.Pose
import com.adviento.calendario.ui.screens.platformer.components.CharacterPicker
import com.adviento.calendario.ui.screens.platformer.components.GameCanvas
import com.adviento.calendario.ui.screens.platformer.components.GameControls
import com.adviento.calendario.ui.components.game16.drawCoinIcon
import com.adviento.calendario.ui.components.game16.rememberCoinImage
import com.adviento.calendario.ui.screens.platformer.components.drawHeartArt
import com.adviento.calendario.ui.screens.platformer.components.keyboardControls
import com.adviento.calendario.ui.theme.PlatformerColors
import com.adviento.calendario.ui.theme.Spacing
import com.adviento.calendario.ui.components.game16.StripArt
import com.adviento.calendario.ui.components.game16.rememberSceneArt
import com.adviento.calendario.ui.components.game16.rememberObjectArt
import com.adviento.calendario.ui.components.game16.rememberCharacterArt

data class PlatformerActions(
    val onPick: (PlatformerCharacter) -> Unit = {},
    val onSelectLevel: (Int?) -> Unit = {},
    val onFrame: (Float) -> Unit = {},
    val onLeft: (Boolean) -> Unit = {},
    val onRight: (Boolean) -> Unit = {},
    val onJump: (Boolean) -> Unit = {},
    val onAttack: (Boolean) -> Unit = {},
    val onRestart: () -> Unit = {},
    val onChangeCharacter: () -> Unit = {},
    val onExit: () -> Unit = {},
    val onOpenMachine: () -> Unit = {},
)

/** Segundos de festejo antes de mostrar el cartel de nivel terminado. */
private const val WIN_CARD_AFTER = 1.3f

@Composable
fun PlatformerScreen(uiState: PlatformerUiState, actions: PlatformerActions, modifier: Modifier = Modifier) {
    val objects = rememberObjectArt()
    when (uiState) {
        is PlatformerUiState.Picking -> {
            val art = rememberCharacterArt(PlatformerCharacter.entries, setOf(Pose.Idle))
            CharacterPicker(
                art = art,
                selectedDay = uiState.day,
                chooseLevel = uiState.chooseLevel,
                onSelectDay = actions.onSelectLevel,
                onPick = actions.onPick,
                onExit = actions.onExit,
                modifier = modifier,
            )
        }
        is PlatformerUiState.Playing -> {
            val art = rememberCharacterArt(listOf(uiState.character), Pose.entries.toSet())
            val onFrame by rememberUpdatedState(actions.onFrame)
            LaunchedEffect(uiState.character, uiState.level) {
                var last = withFrameNanos { it }
                while (true) {
                    withFrameNanos { now ->
                        onFrame(((now - last) / 1_000_000_000f).coerceAtMost(0.05f))
                        last = now
                    }
                }
            }
            val scene = rememberSceneArt(uiState.level.scene)
            Box(
                modifier
                    .fillMaxSize()
                    .keyboardControls(actions.onLeft, actions.onRight, actions.onJump, actions.onAttack),
            ) {
                GameCanvas(
                    level = uiState.level,
                    snapshot = uiState.snapshot,
                    scene = scene,
                    objects = objects,
                    character = uiState.character,
                    characterArt = art[uiState.character],
                    modifier = Modifier.fillMaxSize(),
                )
                GameHud(uiState.snapshot, objects, actions, Modifier.align(Alignment.TopCenter))
                GameControls(
                    onLeft = actions.onLeft,
                    onRight = actions.onRight,
                    onJump = actions.onJump,
                    onAttack = actions.onAttack,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
                val won = uiState.snapshot.wonTime
                if (won != null && won > WIN_CARD_AFTER) {
                    WinCard(uiState.snapshot.coinsCollected, uiState.decorWon, actions, Modifier.align(Alignment.Center))
                }
            }
        }
    }
}

@Composable
private fun GameHud(
    snapshot: PlatformerSnapshot,
    objects: Map<String, StripArt>,
    actions: PlatformerActions,
    modifier: Modifier = Modifier,
) {
    val hearts = snapshot.hearts
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val heartsLabel = pluralStringResource(R.plurals.platformer_hearts, hearts, hearts)
        Canvas(
            Modifier
                .size(width = 120.dp, height = 36.dp)
                .semantics { contentDescription = heartsLabel },
        ) {
            val s = size.height * 0.8f
            for (i in 0 until PlatformerTuning.HEARTS) {
                drawHeartArt(objects, Offset(s * 0.6f + i * s * 1.25f, size.height / 2), s, full = i < hearts)
            }
        }
        CoinCounter(snapshot.coins.map { it.collectedAt != null })
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            HudButton(stringResource(R.string.platformer_restart), actions.onRestart)
            HudButton(stringResource(R.string.platformer_change_character), actions.onChangeCharacter)
            HudButton(stringResource(R.string.platformer_exit), actions.onExit)
        }
    }
}

/** Las monedas del nivel: llenas las que ya se agarraron. */
@Composable
private fun CoinCounter(collected: List<Boolean>, modifier: Modifier = Modifier) {
    if (collected.isEmpty()) return
    val count = collected.count { it }
    val coin = rememberCoinImage()
    val label = pluralStringResource(R.plurals.platformer_coins, count, count, collected.size)
    Canvas(
        modifier
            .size(width = 110.dp, height = 36.dp)
            .semantics { contentDescription = label },
    ) {
        val s = size.height * 0.75f
        collected.forEachIndexed { i, got ->
            drawCoinIcon(coin, Offset(s * 0.6f + i * s * 1.3f, size.height / 2), s, got)
        }
    }
}

@Composable
private fun HudButton(label: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.background(PlatformerColors.controlFill, RoundedCornerShape(50)),
    ) {
        Text(label, color = PlatformerColors.ink, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun WinCard(coins: Int, decor: List<FurnitureKind>, actions: PlatformerActions, modifier: Modifier = Modifier) {
    Box(
        Modifier
            .fillMaxSize()
            .background(PlatformerColors.scrim),
    ) {
        Row(
            modifier = modifier
                .align(Alignment.Center)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                .padding(Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (decor.isNotEmpty()) DecorWon(decor, Modifier.width(250.dp))
            Column(
                modifier = Modifier.width(310.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Text(
                    stringResource(R.string.platformer_won_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    pluralStringResource(R.plurals.platformer_won_coins, coins, coins, PlatformerLevels.COINS_PER_LEVEL),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val button = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                Button(onClick = actions.onOpenMachine, modifier = button) { Text(stringResource(R.string.platformer_go_machine)) }
                OutlinedButton(onClick = actions.onRestart, modifier = button) { Text(stringResource(R.string.platformer_play_again)) }
                OutlinedButton(onClick = actions.onExit, modifier = button) { Text(stringResource(R.string.platformer_go_menu)) }
            }
        }
    }
}

/** Los adornos que dio el nivel, de a dos por fila. */
@Composable
private fun DecorWon(decor: List<FurnitureKind>, modifier: Modifier = Modifier) {
    val art = rememberHouseArt(remember(decor) { decor.mapTo(HashSet()) { FurnitureView(it, Facing.Front) } })
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(
            stringResource(R.string.platformer_won_decor),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        for (row in decor.chunked(2)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                for (kind in row) {
                    Column(Modifier.width(120.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            art.furniture(kind, Facing.Front)?.let { Image(it, contentDescription = null) }
                        }
                        Text(
                            stringResource(if (kind.isCarpetPiece) R.string.platformer_won_carpet else kind.label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
