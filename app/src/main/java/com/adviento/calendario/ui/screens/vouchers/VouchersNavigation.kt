package com.adviento.calendario.ui.screens.vouchers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.adviento.calendario.AppContainer

@Composable
fun VouchersNavigation(container: AppContainer, onOpenMenu: () -> Unit) {
    val viewModel: VouchersViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                VouchersViewModel(
                    container.contentRepository,
                    container.calendar.progressRepository,
                    container.calendar.redeemVoucher,
                    container.appSound,
                )
            }
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    VouchersScreen(uiState, onOpenMenu, viewModel::onRedeem)
}
