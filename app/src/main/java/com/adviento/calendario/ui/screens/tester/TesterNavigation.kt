package com.adviento.calendario.ui.screens.tester

import android.util.Log
import com.adviento.calendario.domain.game16.GameRules
import java.io.IOException
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer
import kotlinx.coroutines.launch

/** Monedas que regala el botón del Tester para probar la máquina. */
private const val TESTER_GIFT_COINS = 3

@Composable
fun TesterNavigation(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenGame: () -> Unit,
    onOpenPlatformer: () -> Unit,
    onOpenHouse: () -> Unit,
) {
    val viewModel: TesterViewModel = viewModel(factory = testerViewModelFactory(container))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val sessionEgg by container.easterEggSession.current.collectAsStateWithLifecycle()
    TesterScreen(
        uiState = uiState,
        currentEasterEgg = sessionEgg?.id,
        actions = TesterActions(
            onDaySelected = viewModel::onDaySelected,
            onSimulatedDayChanged = viewModel::onSimulatedDayChanged,
            onForcedChanged = viewModel::onForcedChanged,
            onUseInAppChanged = viewModel::onUseInAppChanged,
            onOpenDoor = viewModel::onOpenDoor,
            onCodeChanged = viewModel::onCodeChanged,
            onCodeSubmitted = viewModel::onCodeSubmitted,
            onVouchersCleared = viewModel::onVouchersCleared,
            onHintSolvedChanged = viewModel::onHintSolvedChanged,
            onReset = viewModel::onReset,
            onTestNotification = { day -> container.unlockAlarms.scheduleTest(day, delaySeconds = 10) },
            onShowEasterEgg = { egg ->
                container.easterEggSession.force(egg)
                onBack()
            },
            onResetEasterEggs = { scope.launch { container.resetEasterEggs() } },
            onClearVideos = { scope.launch { container.dayVideos.clearDownloads() } },
            onOpenGame = onOpenGame,
            onOpenPlatformer = onOpenPlatformer,
            onOpenHouse = onOpenHouse,
            onGiftCoins = {
                scope.launch {
                    try {
                        container.gameProgress.update { GameRules.giftCoins(it, TESTER_GIFT_COINS) }
                    } catch (e: IOException) {
                        Log.w("TesterNavigation", "No se pudieron regalar monedas", e)
                    }
                }
            },
        ),
    )
}

private fun testerViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer {
        val tester = container.tester
        TesterViewModel(
            contentRepository = container.contentRepository,
            progressRepository = tester.session.progressRepository,
            settingsRepository = tester.settingsRepository,
            doorAccess = tester.session.doorAccess,
            openDoor = tester.session.openDoor,
            validateCode = tester.session.validateCode,
            drawVouchers = tester.session.drawVouchers,
            solveHint = tester.session.solveHint,
            treeRepository = tester.session.treeRepository,
            houseRepository = tester.houseRepository,
            gameRepository = tester.gameRepository,
        )
    }
}
