package com.adviento.calendario.model

import com.adviento.calendario.testCalendar
import com.adviento.calendario.testDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AdventCalendarTest {
    @Test
    fun `acepta los 24 dias y permite buscarlos`() = assertEquals(24, testCalendar().day(24).day)

    @Test
    fun `rechaza un calendario incompleto`() {
        assertThrows(IllegalArgumentException::class.java) { AdventCalendar((1..23).map { testDay(it) }) }
    }

    @Test
    fun `rechaza dias repetidos`() {
        assertThrows(IllegalArgumentException::class.java) {
            AdventCalendar((1..23).map { testDay(it) } + testDay(23))
        }
    }

    @Test
    fun `rechaza dias fuera de rango`() {
        assertThrows(IllegalArgumentException::class.java) { testDay(25) }
        assertThrows(IllegalArgumentException::class.java) { testDay(0) }
    }

    @Test
    fun `rechaza un codigo en blanco`() {
        assertThrows(IllegalArgumentException::class.java) { testDay(1, code = "   ") }
    }

    @Test
    fun `rechaza un dia sin stickers`() {
        assertThrows(IllegalArgumentException::class.java) { testDay(1, stickers = emptyList()) }
    }
}
