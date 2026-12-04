package com.adviento.calendario.ui.screens.calendar

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.adviento.calendario.R
import com.adviento.calendario.model.EasterEggId
import com.adviento.calendario.sound.ClipPlayer
import com.adviento.calendario.sound.SilentClipSession
import com.adviento.calendario.sound.SoundEffect
import com.adviento.calendario.ui.components.CelebrationOverlay
import com.adviento.calendario.ui.components.DoorStatus
import com.adviento.calendario.ui.components.MessagePanel
import com.adviento.calendario.ui.eastereggs.DiscoOverlay
import com.adviento.calendario.ui.eastereggs.MoodLightOverlay
import com.adviento.calendario.ui.eastereggs.EasterEggStage
import com.adviento.calendario.ui.eastereggs.EggEffects
import com.adviento.calendario.ui.eastereggs.RainOverlay
import com.adviento.calendario.ui.eastereggs.UiiaiParty
import com.adviento.calendario.ui.eastereggs.WhiteFlash
import com.adviento.calendario.ui.eastereggs.partyColor
import com.adviento.calendario.ui.screens.calendar.components.CalendarDoorGrid
import com.adviento.calendario.ui.screens.calendar.components.CalendarHeader
import com.adviento.calendario.ui.screens.calendar.components.LockedNoticeBanner
import com.adviento.calendario.ui.screens.calendar.components.NotificationPromptCard
import com.adviento.calendario.ui.screens.calendar.components.TesterDataBanner
import com.adviento.calendario.ui.theme.AdvientoTheme
import com.adviento.calendario.ui.theme.EggPalette
import com.adviento.calendario.ui.theme.Spacing
import kotlinx.coroutines.flow.first

data class CalendarActions(
    val onOpenDay: (Int) -> Unit = {},
    val onLockedDoorClick: (Int) -> Unit = {},
    val onDoorOpening: () -> Unit = {},
    val onNoticeDismissed: () -> Unit = {},
    val onSoundToggled: () -> Unit = {},
    val onOpenSettings: () -> Unit = {},
    val onOpenTester: (() -> Unit)? = null,
    val onEnableNotifications: () -> Unit = {},
    val onDismissNotificationPrompt: () -> Unit = {},
    val onEasterEggFound: (EasterEggId) -> Unit = {},
    val onUiiaiActivated: () -> Unit = {},
    val onEasterEggSound: (SoundEffect) -> Unit = {},
    val onPlayClip: ClipPlayer = ClipPlayer { SilentClipSession(it.fallbackMillis) },
)

@Composable
fun CalendarScreen(
    uiState: CalendarUiState,
    actions: CalendarActions,
    modifier: Modifier = Modifier,
    showNotificationPrompt: Boolean = false,
) {
    when (uiState) {
        CalendarUiState.Loading -> Unit
        is CalendarUiState.ContentError -> MessagePanel(
            title = stringResource(R.string.content_error_title),
            body = stringResource(R.string.content_error_body, uiState.reason),
            modifier = modifier,
        )
        CalendarUiState.StorageError -> MessagePanel(
            title = stringResource(R.string.storage_error_title),
            body = stringResource(R.string.storage_error_body),
            modifier = modifier,
        )
        is CalendarUiState.Ready -> CalendarContent(uiState, actions, showNotificationPrompt, modifier)
    }
}

@Composable
private fun CalendarContent(
    state: CalendarUiState.Ready,
    actions: CalendarActions,
    showNotificationPrompt: Boolean,
    modifier: Modifier = Modifier,
) {
    var party by remember { mutableStateOf(false) }
    var flashes by remember { mutableIntStateOf(0) }
    var rain by remember { mutableStateOf(false) }
    var disco by remember { mutableStateOf(false) }
    var confetti by remember { mutableIntStateOf(0) }
    var moodLight by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    // Cuando el Tester elige un easter egg, la vista baja hasta el escenario.
    var scrolledForForced by rememberSaveable { mutableIntStateOf(state.easterEggForcedTimes) }
    LaunchedEffect(state.easterEggForcedTimes) {
        if (state.easterEggForcedTimes == scrolledForForced) return@LaunchedEffect
        scrolledForForced = state.easterEggForcedTimes
        val bottom = snapshotFlow { scroll.maxValue }.first { it > 0 }
        scroll.animateScrollTo(bottom)
    }
    Box(
        modifier
            .fillMaxSize()
            .background(if (party) partyColor() else Color.Transparent),
    ) {
        // El escenario de los easter eggs va pegado al borde de abajo (sobre la barra), aunque sobre lugar.
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val viewport = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scroll)
                    .heightIn(min = viewport)
                    .padding(start = Spacing.md, end = Spacing.md, top = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                CalendarHeader(state.soundEnabled, actions.onSoundToggled, actions.onOpenSettings, actions.onOpenTester)
                if (state.usingTesterData) TesterDataBanner()
                if (showNotificationPrompt) {
                    NotificationPromptCard(actions.onEnableNotifications, actions.onDismissNotificationPrompt)
                }
                CalendarDoorGrid(
                    doors = state.doors,
                    onOpenDay = actions.onOpenDay,
                    onLockedDoorClick = actions.onLockedDoorClick,
                    onDoorOpening = actions.onDoorOpening,
                )
                Spacer(Modifier.weight(1f))
                key(state.easterEggForcedTimes) {
                    EasterEggStage(
                        egg = state.easterEgg,
                        partyActive = party,
                        uiiaiActivated = state.uiiaiActivated,
                        onUiiaiActivated = actions.onUiiaiActivated,
                        effects = EggEffects(
                            playClip = actions.onPlayClip,
                            onSound = actions.onEasterEggSound,
                            onFlash = { flashes++ },
                            onRainChange = { rain = it },
                            onPartyStart = { party = true },
                            onDiscoChange = { disco = it },
                            onConfetti = { confetti++ },
                            onMoodLightChange = { moodLight = it },
                        ),
                        onFound = actions.onEasterEggFound,
                    )
                }
            }
        }
        RainOverlay(rain)
        DiscoOverlay(disco)
        MoodLightOverlay(moodLight)
        if (confetti > 0) key(confetti) { CelebrationOverlay(onFinished = { confetti = 0 }) }
        if (party) UiiaiParty(actions.onPlayClip, onFinished = { party = false })
        state.lockedNotice?.let {
            LockedNoticeBanner(
                notice = it,
                onDismiss = actions.onNoticeDismissed,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(Spacing.md),
            )
        }
        if (flashes > 0) WhiteFlash(flashes)
    }
}

@Preview(showBackground = true, heightDp = 900)
@Composable
private fun CalendarPreview() {
    AdvientoTheme {
        CalendarScreen(
            uiState = CalendarUiState.Ready(
                doors = (1..24).map {
                    CalendarDoor(
                        it,
                        when {
                            it < 3 -> DoorStatus.Revealed
                            it < 5 -> DoorStatus.Opened
                            it == 5 -> DoorStatus.Available
                            else -> DoorStatus.Locked
                        },
                    )
                },
                soundEnabled = true,
                usingTesterData = true,
                lockedNotice = null,
                notificationPromptDismissed = false,
                notificationPermissionAsked = false,
                notificationsEnabled = true,
                easterEgg = EasterEggId.BlackCat,
            ),
            actions = CalendarActions(onOpenTester = {}),
            showNotificationPrompt = true,
        )
    }
}
