package com.adviento.calendario.domain.time

import com.adviento.calendario.FakeDoorAccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SwitchingDoorAccessTest {
    private val useTester = MutableStateFlow(false)
    private val access = SwitchingDoorAccess(FakeDoorAccess(1), FakeDoorAccess(1, 2, 3), useTester)

    @Test
    fun `usa el acceso real o el del tester segun el interruptor`() = runTest {
        assertEquals(setOf(1), access.unlockedDays.first())
        useTester.value = true
        assertEquals(setOf(1, 2, 3), access.unlockedDays.first())
    }
}
