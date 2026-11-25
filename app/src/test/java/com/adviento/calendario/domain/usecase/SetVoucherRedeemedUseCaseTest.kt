package com.adviento.calendario.domain.usecase

import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeDoorAccess
import com.adviento.calendario.FakeProgressRepository
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SetVoucherRedeemedUseCaseTest {
    private val progress = FakeProgressRepository()
    private val clock = FakeClock("2026-12-03T12:00:00")
    private val openDoor = OpenDoorUseCase(progress, FakeDoorAccess(3), clock)
    private val setRedeemed = SetVoucherRedeemedUseCase(progress, clock)

    private val redeemedAt get() = progress.progress.value.day(3).voucherRedeemedAt

    @Test
    fun `se canjea sin necesidad de codigo`() = runTest {
        openDoor(3)
        assertTrue(setRedeemed(3, true))
        assertEquals(clock.instant, redeemedAt)
    }

    @Test
    fun `puede volver a disponible`() = runTest {
        openDoor(3)
        setRedeemed(3, true)
        assertTrue(setRedeemed(3, false))
        assertNull(redeemedAt)
    }

    @Test
    fun `canjear dos veces conserva la fecha`() = runTest {
        openDoor(3)
        setRedeemed(3, true)
        val original = clock.instant
        clock.instant += Duration.ofHours(1)
        setRedeemed(3, true)
        assertEquals(original, redeemedAt)
    }

    @Test
    fun `no se canjea con la puerta cerrada`() = runTest {
        assertFalse(setRedeemed(3, true))
        assertNull(redeemedAt)
    }
}
