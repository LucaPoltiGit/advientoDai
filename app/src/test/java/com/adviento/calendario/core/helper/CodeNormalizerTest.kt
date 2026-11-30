package com.adviento.calendario.core.helper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CodeNormalizerTest {
    @Test
    fun `ignora mayusculas`() = assertEquals(normalizeCode("ESTRELLA"), normalizeCode("esTrella"))

    @Test
    fun `ignora todos los espacios incluso el no separable`() =
        assertEquals(normalizeCode("ABC123"), normalizeCode("  a b\tc 1 2\n3 "))

    @Test
    fun `una enie compuesta equivale a una descompuesta`() =
        assertEquals(normalizeCode("piña"), normalizeCode("piña"))

    @Test
    fun `ignora tildes dieresis y la enie`() {
        assertEquals(normalizeCode("ÑANDU"), normalizeCode("ñandú"))
        assertEquals(normalizeCode("NANDU"), normalizeCode("Ñandú"))
        assertEquals(normalizeCode("PINGUINO"), normalizeCode("pingüino"))
        assertEquals(normalizeCode("PALOBORRACHO"), normalizeCode("Palo borracho"))
    }

    @Test
    fun `mantiene distintos los codigos distintos`() =
        assertNotEquals(normalizeCode("A-1"), normalizeCode("A1"))
}
