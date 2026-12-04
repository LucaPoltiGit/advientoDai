package com.adviento.calendario.domain.usecase

import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.model.AdventProgress
import com.adviento.calendario.model.DayProgress
import com.adviento.calendario.model.VoucherKind
import java.time.Instant
import kotlin.random.Random
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VoucherUseCasesTest {
    private val progress = FakeProgressRepository().apply {
        progress.value = AdventProgress().with(4, DayProgress(openedAt = Instant.EPOCH))
    }

    @Test
    fun `la ruleta reparte entre 1 y 3 vales de la lista y siempre devuelve los mismos`() = runTest {
        repeat(50) { seed ->
            progress.progress.value = AdventProgress().with(4, DayProgress(openedAt = Instant.EPOCH))
            val draw = DrawVouchersUseCase(progress, Random(seed))
            val won = draw(4).orEmpty()
            assertTrue("$won", won.size in 1..3)
            assertTrue("$won", won.none { it.unlimited })
            assertEquals(won, draw(4))
            assertEquals(won, progress.progress.value.day(4).vouchers)
        }
    }

    @Test
    fun `salen las tres cantidades`() = runTest {
        val sizes = (0 until 60).map { seed ->
            progress.progress.value = AdventProgress().with(4, DayProgress(openedAt = Instant.EPOCH))
            DrawVouchersUseCase(progress, Random(seed))(4).orEmpty().size
        }.toSet()
        assertEquals(setOf(1, 2, 3), sizes)
    }

    @Test
    fun `con la puerta cerrada no reparte nada`() = runTest {
        assertNull(DrawVouchersUseCase(progress)(9))
        assertNull(progress.progress.value.day(9).vouchers)
    }

    @Test
    fun `el tester puede volver a cerrar la caja`() = runTest {
        val draw = DrawVouchersUseCase(progress)
        draw(4)
        draw.clear(4)
        assertNull(progress.progress.value.day(4).vouchers)
    }

    @Test
    fun `canjear descuenta uno y no deja pasar de cero`() = runTest {
        progress.progress.value = AdventProgress()
            .with(1, DayProgress(openedAt = Instant.EPOCH, vouchers = listOf(VoucherKind.Massage, VoucherKind.Massage)))
        val redeem = RedeemVoucherUseCase(progress)
        assertTrue(redeem(VoucherKind.Massage))
        assertEquals(mapOf(VoucherKind.Massage to 1), progress.progress.value.availableVouchers())
        assertTrue(redeem(VoucherKind.Massage))
        assertFalse(redeem(VoucherKind.Massage))
        assertFalse(redeem(VoucherKind.Movie))
        assertEquals(emptyMap<VoucherKind, Int>(), progress.progress.value.availableVouchers())
    }

    @Test
    fun `los infinitos no se descuentan`() = runTest {
        assertTrue(RedeemVoucherUseCase(progress)(VoucherKind.Hugs))
        assertEquals(emptyMap<VoucherKind, Int>(), progress.progress.value.redeemedVouchers)
    }

    @Test
    fun `el 8 no gira la ruleta y trae un vale de cada tipo`() = runTest {
        progress.progress.value = AdventProgress().with(8, DayProgress(openedAt = Instant.EPOCH))
        assertEquals(VoucherKind.prizes, DrawVouchersUseCase(progress, Random(1))(8))
        assertFalse(VoucherPlan.spinsRoulette(8))
        assertTrue(VoucherPlan.invitesToTree(8))
    }

    @Test
    fun `el 24 gira la ruleta y suma uno de cada tipo`() = runTest {
        repeat(20) { seed ->
            progress.progress.value = AdventProgress().with(24, DayProgress(openedAt = Instant.EPOCH))
            val won = DrawVouchersUseCase(progress, Random(seed))(24).orEmpty()
            assertTrue("$won", won.size - VoucherKind.prizes.size in 1..3)
            assertEquals(VoucherKind.prizes, won.takeLast(VoucherKind.prizes.size))
        }
        assertTrue(VoucherPlan.spinsRoulette(24))
    }
}
