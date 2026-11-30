package com.adviento.calendario.ui.screens.vouchers

import com.adviento.calendario.FakeContentRepository
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.domain.usecase.RedeemVoucherUseCase
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.model.VoucherKind
import com.adviento.calendario.sound.AppSound
import com.adviento.calendario.sound.SoundEffect
import java.time.Instant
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
    private val played = mutableListOf<SoundEffect>()
    private val dispatcher = UnconfinedTestDispatcher()
    private val progress = FakeProgressRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `junta los vales de todos los dias por tipo y los descuenta al canjear`() = runTest(dispatcher) {
        progress.progress.value = AdventProgress()
            .with(1, DayProgress(openedAt = Instant.EPOCH, vouchers = listOf(VoucherKind.Food, VoucherKind.Mate)))
            .with(2, DayProgress(openedAt = Instant.EPOCH, vouchers = listOf(VoucherKind.Mate)))
            .with(3, DayProgress(openedAt = Instant.EPOCH))
        val viewModel = VouchersViewModel(FakeContentRepository(), progress, RedeemVoucherUseCase(progress), AppSound { played += it })
        backgroundScope.launch(dispatcher) { viewModel.uiState.collect {} }
        val ready = { viewModel.uiState.value as VouchersUiState.Ready }

        assertEquals(listOf(VoucherStack(VoucherKind.Mate, 2), VoucherStack(VoucherKind.Food, 1)), ready().available)
        assertEquals(listOf(VoucherKind.Kisses, VoucherKind.Hugs), ready().unlimited)
        assertEquals(22, ready().closedBoxes)
        assertEquals(3, ready().totalAvailable)

        viewModel.onRedeem(VoucherKind.Food)
        viewModel.onRedeem(VoucherKind.Kisses)
        assertEquals(listOf(VoucherStack(VoucherKind.Mate, 2)), ready().available)
        assertEquals(listOf(VoucherKind.Kisses, VoucherKind.Hugs), ready().unlimited)
        assertEquals(listOf(SoundEffect.Stamp, SoundEffect.Kiss), played)
    }
}
