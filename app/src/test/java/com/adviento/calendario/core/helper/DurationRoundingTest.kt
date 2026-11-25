package com.adviento.calendario.core.helper

import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Test

class DurationRoundingTest {
    @Test
    fun `redondea hacia arriba para no prometer antes de tiempo`() {
        assertEquals(1, Duration.ofSeconds(1).ceilMinutes())
        assertEquals(1, Duration.ofSeconds(60).ceilMinutes())
        assertEquals(2, Duration.ofSeconds(61).ceilMinutes())
        assertEquals(0, Duration.ZERO.ceilMinutes())
    }
}
