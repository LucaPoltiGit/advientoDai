package com.adviento.calendario.domain.tree

import com.adviento.calendario.model.TreePoint
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeGeometryTest {
    @Test
    fun `el centro, los pisos y el tronco son arbol`() {
        listOf(TreePoint(0.5f, 0.2f), TreePoint(0.5f, 0.5f), TreePoint(0.15f, 0.85f), TreePoint(0.5f, 0.92f))
            .forEach { assertTrue("$it", TreeGeometry.isOnTree(it)) }
    }

    @Test
    fun `apenas afuera del borde todavia cuenta`() {
        assertTrue(TreeGeometry.isOnTree(TreePoint(0.5f + 0.47f, 0.88f)))
    }

    @Test
    fun `la pared, el cielo de la estrella y el piso no son arbol`() {
        listOf(TreePoint(0.05f, 0.1f), TreePoint(0.95f, 0.3f), TreePoint(0.5f, 0.03f), TreePoint(0.1f, 0.98f), TreePoint(0.2f, 0.25f))
            .forEach { assertFalse("$it", TreeGeometry.isOnTree(it)) }
    }
}
