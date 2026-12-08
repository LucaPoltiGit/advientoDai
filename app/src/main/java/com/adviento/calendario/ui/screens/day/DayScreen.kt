package com.adviento.calendario.ui.screens.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.adviento.calendario.R
import com.adviento.calendario.domain.repository.VideoState
import com.adviento.calendario.model.AdventDay
import com.adviento.calendario.model.DayHint
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.model.Drawing
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.AdventDoor
import com.adviento.calendario.ui.components.CelebrationOverlay
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.components.doorStatus
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.components.video.VideoPlayerDialog
import com.adviento.calendario.ui.screens.day.components.CodeEntryCard
import com.adviento.calendario.ui.screens.day.components.HintCard
import com.adviento.calendario.ui.screens.day.components.PhraseBlock
import com.adviento.calendario.ui.screens.day.components.RevealedContent
import com.adviento.calendario.ui.screens.day.components.TreeKitCard
import com.adviento.calendario.ui.screens.day.components.VoucherBox
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.Spacing
import java.time.Instant

data class DayActions(
    val onBack: () -> Unit = {},
    val onCodeChanged: (String) -> Unit = {},
    val onCodeSubmitted: () -> Unit = {},
    val onVoucherBoxOpened: () -> Unit = {},
    val onCelebrationFinished: () -> Unit = {},
    val onHintSolved: () -> Unit = {},
    val onGameSound: (SoundEffect) -> Unit = {},
    val onPlayVideo: () -> Unit = {},
    val onReloadVideo: () -> Unit = {},
    val onVideoClosed: () -> Unit = {},
    val onOpenTree: () -> Unit = {},
)

@Composable
fun DayScreen(uiState: DayUiState, actions: DayActions, modifier: Modifier = Modifier) {
    when (uiState) {
        DayUiState.Loading -> Unit
        is DayUiState.ContentError -> MessagePanel(
            title = stringResource(R.string.content_error_title),
            body = stringResource(R.string.content_error_body, uiState.reason),
            modifier = modifier,
        )
        DayUiState.StorageError -> MessagePanel(
            title = stringResource(R.string.storage_error_title),
            body = stringResource(R.string.storage_error_body),
            modifier = modifier,
        )
        is DayUiState.Locked -> MessagePanel(
            title = stringResource(R.string.day_locked_title),
            body = stringResource(R.string.locked_on_date, uiState.day),
            modifier = modifier,
        )
        is DayUiState.Ready -> Box(modifier.fillMaxSize()) {
            DayContent(uiState, actions)
            if (uiState.celebrating) CelebrationOverlay(actions.onCelebrationFinished)
            (uiState.video as? VideoState.Ready)?.let { VideoPlayerDialog(it.path, actions.onVideoClosed) }
        }
    }
}

@Composable
private fun DayContent(state: DayUiState.Ready, actions: DayActions) {
    val day = state.day
    val scroll = rememberScrollState()
    val revealed = remember { BringIntoViewRequester() }
    // Al acertar el código, lo revelado queda abajo: se lleva la vista a su comienzo.
    LaunchedEffect(state.celebrating, state.progress.isRevealed) {
        if (state.celebrating && state.progress.isRevealed) revealed.bringIntoView(Rect(0f, 0f, 1f, 1f))
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(start = Spacing.sm, end = Spacing.md, top = Spacing.sm, bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = actions.onBack) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.back))
            }
            AdventDoor(day.day, doorStatus(state.progress, unlocked = true), Modifier.size(44.dp), showNumber = false)
            Column(Modifier.padding(start = Spacing.md)) {
                Text(
                    stringResource(R.string.tester_day_title, day.day),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    stringResource(R.string.tester_simulated_day, day.day),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        var vouchersShown by rememberSaveable { mutableStateOf(false) }
        Column(Modifier.padding(start = Spacing.sm), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            day.phrase?.let { PhraseBlock(it) }
            HintCard(
                hint = day.hint,
                solved = state.progress.isHintSolved,
                reducedMotion = rememberReducedMotion(),
                onSolved = actions.onHintSolved,
                onSound = actions.onGameSound,
            )
            VoucherBox(
                vouchers = state.progress.vouchers,
                spinning = state.vouchersSpinning,
                onOpen = actions.onVoucherBoxOpened,
                onSound = actions.onGameSound,
                spinsRoulette = state.spinsRoulette,
                bonusCount = state.bonusVouchers,
                treeInvitation = state.treeInvitation,
                onOpenTree = actions.onOpenTree,
                onAllShown = { vouchersShown = true },
            )
            // Los adornos salen del regalo: aparecen apenas se terminan de mostrar los vales.
            val kit = state.treeKit
            if (kit != null && vouchersShown && !state.treeInvitation) {
                TreeKitCard(kit, actions.onOpenTree)
            }
            if (state.progress.isRevealed) {
                RevealedContent(day.drawing, state.video, actions.onPlayVideo, actions.onReloadVideo, Modifier.bringIntoViewRequester(revealed))
            } else {
                CodeEntryCard(state.codeInput, state.wrongCode, actions.onCodeChanged, actions.onCodeSubmitted)
            }
            if (state.saveFailed) {
                Text(
                    stringResource(R.string.feedback_storage),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

private val previewDay = AdventDay(
    day = 5,
    code = "FARO05",
    drawing = Drawing("", "Faro"),
    hint = DayHint.Riddle("Siempre hay una luz que guía tu andar.", "Al lado de una lámpara.", "Lámpara"),
)

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun DayLockedCodePreview() {
    AdvientoTheme {
        DayScreen(
            DayUiState.Ready(previewDay, DayProgress(openedAt = Instant.EPOCH), "", true, false, false, false),
            DayActions(),
        )
    }
}

@Preview(showBackground = true, heightDp = 1100)
@Composable
private fun DayRevealedPreview() {
    AdvientoTheme {
        DayScreen(
            DayUiState.Ready(
                previewDay,
                DayProgress(openedAt = Instant.EPOCH, codeValidatedAt = Instant.EPOCH),
                "",
                false,
                false,
                false,
                false,
            ),
            DayActions(),
        )
    }
}
