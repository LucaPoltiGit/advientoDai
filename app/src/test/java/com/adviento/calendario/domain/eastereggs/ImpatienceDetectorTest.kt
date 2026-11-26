package com.adviento.calendario.domain.eastereggs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImpatienceDetectorTest {
    private val detector = ImpatienceDetector(taps = 3, windowMillis = 2_500)

    @Test
    fun `tres toques seguidos en la misma puerta la ponen impaciente`() {
        assertFalse(detector.register(day = 7, nowMillis = 0))
        assertFalse(detector.register(day = 7, nowMillis = 800))
        assertTrue(detector.register(day = 7, nowMillis = 1_600))
    }

    @Test
    fun `despues de saltar vuelve a contar desde cero`() {
        repeat(3) { detector.register(7, it * 100L) }
        assertFalse(detector.register(7, 400))
        assertFalse(detector.register(7, 500))
        assertTrue(detector.register(7, 600))
    }

    @Test
    fun `toques lentos no cuentan`() {
        assertFalse(detector.register(7, 0))
        assertFalse(detector.register(7, 2_000))
        assertFalse(detector.register(7, 4_000))
        assertEquals(false, detector.register(7, 6_000))
    }

    @Test
    fun `cambiar de puerta reinicia la cuenta`() {
        detector.register(7, 0)
        detector.register(7, 100)
        assertFalse(detector.register(8, 200))
        assertFalse(detector.register(7, 300))
    }
}
