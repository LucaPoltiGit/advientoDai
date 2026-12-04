package com.adviento.calendario.domain.tree

import com.adviento.calendario.model.GarlandWidth
import com.adviento.calendario.model.TreeItem
import com.adviento.calendario.model.TreePoint
import com.adviento.calendario.model.TreeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeEditorTest {
    private val kits = listOfNotNull(TreeCatalog.kit(8), TreeCatalog.kit(9))
    private val line = listOf(TreePoint(0.3f, 0.5f), TreePoint(0.5f, 0.5f), TreePoint(0.7f, 0.5f))

    @Test
    fun `una bolita puesta sale de la bandeja y vuelve al borrarla`() {
        val placed = TreeEditor.placeOrnament(TreeState(), kits, "navidad_1", TreePoint(0.5f, 0.4f))
        assertEquals(9, TreeEditor.availableOrnaments(placed, kits).size)
        assertTrue("navidad_1" !in TreeEditor.availableOrnaments(placed, kits))

        val erased = TreeEditor.eraseAt(placed, TreePoint(0.52f, 0.41f))
        assertEquals(10, TreeEditor.availableOrnaments(erased, kits).size)
    }

    @Test
    fun `no se puede poner dos veces la misma ni una que no se gano`() {
        val placed = TreeEditor.placeOrnament(TreeState(), kits, "navidad_1", TreePoint(0.5f, 0.4f))
        assertSame(placed, TreeEditor.placeOrnament(placed, kits, "navidad_1", TreePoint(0.1f, 0.1f)))
        assertSame(placed, TreeEditor.placeOrnament(placed, kits, "mar_1", TreePoint(0.1f, 0.1f)))
    }

    @Test
    fun `cada cosa nueva lleva un id distinto y queda arriba`() {
        var state = TreeEditor.addGarland(TreeState(), kits, 8, GarlandWidth.Thick, line)
        state = TreeEditor.addLights(state, kits, 9, line)
        assertEquals(listOf(1L, 2L), state.items.map { it.id })
        assertTrue(TreeEditor.eraseAt(state, TreePoint(0.5f, 0.5f)).items.single() is TreeItem.Garland)
    }

    @Test
    fun `un trazo sin largo o con un color no ganado no se guarda`() {
        val dot = listOf(TreePoint(0.5f, 0.5f), TreePoint(0.501f, 0.5f))
        assertEquals(TreeState(), TreeEditor.addGarland(TreeState(), kits, 8, GarlandWidth.Thin, dot))
        assertEquals(TreeState(), TreeEditor.addLights(TreeState(), kits, 20, line))
    }

    @Test
    fun `la goma en un lugar vacio no cambia nada`() {
        val state = TreeEditor.addLights(TreeState(), kits, 8, line)
        assertSame(state, TreeEditor.eraseAt(state, TreePoint(0.5f, 0.9f)))
    }

    @Test
    fun `los puntos se recortan al lienzo y se descartan los pegados`() {
        val points = listOf(TreePoint(-0.2f, 0.5f), TreePoint(0.001f, 0.5f), TreePoint(1.4f, 2f))
        assertEquals(listOf(TreePoint(0f, 0.5f), TreePoint(1f, 1f)), TreeEditor.simplify(points))
    }

    @Test
    fun `arrastrar una bolita la mueve y la deja arriba`() {
        var state = TreeEditor.placeOrnament(TreeState(), kits, "navidad_1", TreePoint(0.5f, 0.4f))
        state = TreeEditor.addLights(state, kits, 8, line)
        val grabbed = TreeEditor.ornamentAt(state, TreePoint(0.5f, 0.4f))
        assertEquals("navidad_1", grabbed?.ornamentId)

        val moved = TreeEditor.moveOrnament(state, grabbed?.id ?: -1, TreePoint(0.4f, 0.8f))
        assertEquals(TreeItem.Ornament(1, "navidad_1", 0.4f, 0.8f), moved.items.last())
        assertEquals(null, TreeEditor.ornamentAt(moved, TreePoint(0.5f, 0.4f)))
    }

    @Test
    fun `en la pared no se cuelga ni se suelta nada`() {
        val wall = TreePoint(0.05f, 0.1f)
        assertEquals(TreeState(), TreeEditor.placeOrnament(TreeState(), kits, "navidad_1", wall))
        val placed = TreeEditor.placeOrnament(TreeState(), kits, "navidad_1", TreePoint(0.5f, 0.4f))
        assertSame(placed, TreeEditor.moveOrnament(placed, 1, wall))
    }

    @Test
    fun `un trazo que cruza la pared queda solo en los tramos sobre el pino`() {
        // De la pared izquierda, por el pino, a la pared derecha y de vuelta al pino.
        val points = (0..40).map { TreePoint(0.02f + it * 0.024f, 0.62f) } + (0..10).map { TreePoint(0.98f - it * 0.03f, 0.7f) }
        val state = TreeEditor.addLights(TreeState(), kits, 8, points)
        assertEquals(2, state.items.size)
        assertTrue(state.items.all { item -> (item as TreeItem.Lights).points.all { TreeGeometry.isOnTree(it) } })
    }

    @Test
    fun `todo afuera del pino no guarda nada`() {
        val wall = listOf(TreePoint(0.02f, 0.05f), TreePoint(0.2f, 0.05f), TreePoint(0.3f, 0.06f))
        assertEquals(TreeState(), TreeEditor.addGarland(TreeState(), kits, 8, GarlandWidth.Thin, wall))
    }
}
