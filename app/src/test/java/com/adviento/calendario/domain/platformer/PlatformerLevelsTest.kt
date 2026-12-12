package com.adviento.calendario.domain.platformer

import com.adviento.calendario.domain.platformer.levels.PlatformerLevels
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reglas que tienen que cumplir los 9 niveles para que se puedan jugar con cualquier personaje. */
class PlatformerLevelsTest {

    private val levels = PlatformerLevels.days.associateWith { PlatformerLevels.build(it) }

    private fun PlatformerLevel.free(cell: Cell) = tile(cell.x, cell.y).let { it == TileType.Empty || it == TileType.Platform }

    @Test
    fun `cada nivel tiene 3 monedas en lugares libres`() {
        for ((day, level) in levels) {
            assertEquals("nivel $day", PlatformerLevels.COINS_PER_LEVEL, level.coins.size)
            for (coin in level.coins) assertTrue("moneda $coin del $day", level.free(coin))
        }
    }

    @Test
    fun `el inicio deja lugar para las personas`() {
        for ((day, level) in levels) {
            val s = level.start
            assertTrue("inicio del $day", level.free(s) && level.free(Cell(s.x, s.y - 1)))
            assertTrue("piso del inicio del $day", !level.free(Cell(s.x, s.y + 1)))
        }
    }

    @Test
    fun `la meta queda apoyada y entera adentro del nivel`() {
        for ((day, level) in levels) {
            val g = level.goal
            assertTrue("meta del $day", g.x + 1 < level.width)
            for (dx in 0..1) {
                assertTrue("lugar de la meta del $day", level.free(Cell(g.x + dx, g.y)) && level.free(Cell(g.x + dx, g.y - 1)))
                assertTrue("piso de la meta del $day", !level.free(Cell(g.x + dx, g.y + 1)))
            }
        }
    }

    @Test
    fun `cada puerta tiene un boton de su color`() {
        for ((day, level) in levels) {
            val colors = level.buttons.map { it.color }.toSet()
            for (door in level.doors) assertTrue("puerta ${door.cell} del $day", door.color in colors)
        }
    }

    @Test
    fun `los ambientes van de a tres`() {
        val scenes = PlatformerLevels.days.map { levels.getValue(it).scene }
        assertEquals(
            List(3) { PlatformerScene.Yard } + List(3) { PlatformerScene.Warehouse } + List(3) { PlatformerScene.Rooftops },
            scenes,
        )
    }
}
