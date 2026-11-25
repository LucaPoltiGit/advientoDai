package com.adviento.calendario.domain.usecase

import com.adviento.calendario.FakeClock
import com.adviento.calendario.FakeDoorAccess
import com.adviento.calendario.FakeProgressRepository
import com.adviento.calendario.model.PhysicalGift
import com.adviento.calendario.testCalendar
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateCodeUseCaseTest {
    private val progress = FakeProgressRepository()
    private val clock = FakeClock("2026-12-24T12:00:00")
    private val openDoor = OpenDoorUseCase(progress, FakeDoorAccess(4, 5), clock)
    private val validate = ValidateCodeUseCase(progress, clock)
    private val calendar = testCalendar(giftDay = 5)

    @Test
    fun `el codigo revela un dia sin regalo`() = runTest {
        openDoor(4)
        assertEquals(ValidateCodeResult.Revealed(null), validate(calendar.day(4), " codigo - 4 "))
        assertEquals(clock.instant, progress.progress.value.day(4).codeValidatedAt)
    }

    @Test
    fun `el mismo codigo entrega el regalo cuando hay`() = runTest {
        openDoor(5)
        assertEquals(
            ValidateCodeResult.Revealed(PhysicalGift("Regalo")),
            validate(calendar.day(5), "CODIGO-5"),
        )
    }

    @Test
    fun `un codigo incorrecto no cambia nada y se puede reintentar`() = runTest {
        openDoor(4)
        val before = progress.progress.value
        repeat(20) { assertEquals(ValidateCodeResult.WrongCode, validate(calendar.day(4), "CODIGO-5")) }
        assertEquals(before, progress.progress.value)
        assertTrue(validate(calendar.day(4), "CODIGO-4") is ValidateCodeResult.Revealed)
    }

    @Test
    fun `no valida con la puerta cerrada`() = runTest {
        assertEquals(ValidateCodeResult.DoorClosed, validate(calendar.day(4), "CODIGO-4"))
        assertFalse(progress.progress.value.day(4).isRevealed)
    }

    @Test
    fun `repetir el codigo conserva la fecha original`() = runTest {
        openDoor(4)
        validate(calendar.day(4), "CODIGO-4")
        val original = clock.instant
        clock.instant += Duration.ofHours(1)
        assertEquals(ValidateCodeResult.AlreadyRevealed, validate(calendar.day(4), "CODIGO-4"))
        assertEquals(original, progress.progress.value.day(4).codeValidatedAt)
    }
}
