package com.adviento.calendario.domain.eastereggs

import com.adviento.calendario.model.EasterEggId
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EasterEggPickerTest {
    @Test
    fun `nunca repite el de la apertura anterior`() {
        val random = Random(7)
        EasterEggId.sessionEggs.forEach { previous ->
            repeat(50) { assertNotEquals(previous, EasterEggPicker.pick(previous, random)) }
        }
    }

    @Test
    fun `con el tiempo salen todos los del sorteo`() {
        val random = Random(3)
        val seen = (1..200).map { EasterEggPicker.pick(null, random) }.toSet()
        assertEquals(EasterEggId.sessionEggs.toSet(), seen)
    }

    @Test
    fun `la puerta impaciente no entra en el sorteo`() {
        assertFalse(EasterEggId.ImpatientDoor in EasterEggId.sessionEggs)
        assertTrue(EasterEggId.ImpatientDoor in EasterEggId.entries)
    }
}
