package com.adviento.calendario.ui.screens.tester

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer

@Composable
fun TesterNavigation(container: AppContainer) {
    val viewModel: TesterViewModel = viewModel(factory = testerViewModelFactory(container))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TesterScreen(
        uiState = uiState,
        actions = TesterActions(
            onDaySelected = viewModel::onDaySelected,
            onSimulatedDayChanged = viewModel::onSimulatedDayChanged,
            onForcedChanged = viewModel::onForcedChanged,
            onUseInAppChanged = viewModel::onUseInAppChanged,
            onOpenDoor = viewModel::onOpenDoor,
            onCodeChanged = viewModel::onCodeChanged,
            onCodeSubmitted = viewModel::onCodeSubmitted,
            onVoucherRedeemedChanged = viewModel::onVoucherRedeemedChanged,
            onReset = viewModel::onReset,
            onTestNotification = { day -> container.unlockAlarms.scheduleTest(day, delaySeconds = 10) },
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
            setVoucherRedeemed = tester.session.setVoucherRedeemed,
        )
    }
}
