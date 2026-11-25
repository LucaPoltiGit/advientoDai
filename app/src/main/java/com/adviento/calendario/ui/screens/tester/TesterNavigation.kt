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
            onOpenDoor = viewModel::onOpenDoor,
            onCodeChanged = viewModel::onCodeChanged,
            onCodeSubmitted = viewModel::onCodeSubmitted,
            onVoucherRedeemedChanged = viewModel::onVoucherRedeemedChanged,
            onReset = viewModel::onReset,
        ),
    )
}

private fun testerViewModelFactory(container: AppContainer) = viewModelFactory {
    initializer {
        val tester = container.tester
        TesterViewModel(
            contentRepository = container.contentRepository,
            progressRepository = tester.progressRepository,
            settingsRepository = tester.settingsRepository,
            doorAccess = tester.doorAccess,
            openDoor = tester.openDoor,
            validateCode = tester.validateCode,
            setVoucherRedeemed = tester.setVoucherRedeemed,
        )
    }
}
