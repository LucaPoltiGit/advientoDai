package com.adviento.calendario.domain.tree

import com.adviento.calendario.core.constants.LAST_DAY
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeCatalogTest {
    @Test
    fun `hay un paquete por dia del 8 al 24`() {
        assertEquals((8..LAST_DAY).toList(), TreeCatalog.kits.map { it.day })
        assertEquals("navidad", TreeCatalog.kit(8)?.pack)
        assertEquals("navidad2", TreeCatalog.kit(24)?.pack)
    }

    @Test
    fun `cada bolita es unica y tiene su imagen`() {
        val ids = TreeCatalog.kits.flatMap { it.ornaments }
        assertEquals(17 * TreeKit.ORNAMENTS_PER_KIT, ids.toSet().size)
        val missing = ids.filterNot { File("src/main/assets", TreeCatalog.ornamentAsset(it)).isFile }
        assertTrue("Faltan: $missing", missing.isEmpty())
    }
}
