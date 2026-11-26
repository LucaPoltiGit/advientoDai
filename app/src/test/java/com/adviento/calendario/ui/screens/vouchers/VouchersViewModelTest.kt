package com.adviento.calendario.ui.screens.vouchers

import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.domain.usecase.SetVoucherRedeemedUseCase
import com.adviento.calendario.ui.screens.progressOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VouchersViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val progress = FakeProgressRepository()
    private val clock = FakeClock("2026-12-10T10:00:00")

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `los vales de puertas abiertas se separan en disponibles y canjeados`() = runTest(dispatcher) {
        progress.progress.value = progressOf(opened = listOf(1, 3), revealed = listOf(2))
        val viewModel = VouchersViewModel(FakeContentRepository(), progress, SetVoucherRedeemedUseCase(progress, clock))
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        val ready = { viewModel.uiState.value as VouchersUiState.Ready }
        assertEquals(listOf(1, 2, 3), ready().available.map { it.day })
        assertEquals("Vale 1", ready().available.first().title)
        viewModel.onRedeemedChanged(2, true)
        assertEquals(listOf(1, 3), ready().available.map { it.day })
        assertEquals(listOf(2), ready().redeemed.map { it.day })
        assertEquals(21, ready().pendingCount)
    }
}
