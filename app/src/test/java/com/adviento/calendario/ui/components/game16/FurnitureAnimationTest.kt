package com.adviento.calendario.ui.components.game16

import com.adviento.calendario.domain.house.FurnitureUse
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.Resident
import java.io.File
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FurnitureAnimationTest {

    private val animation = FurnitureAnimation("x", 4, 320, intro = listOf(0, 1, 2), loop = listOf(5, 6), fps = 2f, loopFps = 1f)

    @Test
    fun `la entrada se ve una vez y despues se repite el bucle`() {
        assertEquals(0, animation.frameAt(0f))
        assertEquals(2, animation.frameAt(1.4f))
        assertEquals(5, animation.frameAt(1.6f))
        assertEquals(6, animation.frameAt(2.6f))
        assertEquals(5, animation.frameAt(3.6f))
        assertEquals(6, animation.frameAt(1_002.6f))
    }

    @Test
    fun `cada gato tiene su animacion`() {
        val pistacho = animation.copy(asset = "pistacho")
        val bed = animation.copy(asset = "cama")
        val all = FurnitureAnimations(mapOf("cat_bed_pistacho" to pistacho, "bed" to bed))
        assertEquals(pistacho, all.of(FurnitureKind.CatBed, Resident.Pistacho))
        assertNull(all.of(FurnitureKind.CatBed, Resident.Almendra))
        assertEquals(bed, all.of(FurnitureKind.Bed, Resident.Dai))
        assertEquals(setOf(FurnitureKind.CatBed, FurnitureKind.Bed), all.kinds)
    }

    @Test
    fun `todos los muebles tienen animacion menos el lavamanos y el arbolito`() {
        val assets = File("src/main/assets")
        val json = Json { ignoreUnknownKeys = true }
        val root = json.parseToJsonElement(File(assets, "house/animations.json").readText())
        val byKey: Map<String, FurnitureAnimation> = json.decodeFromJsonElement(root.jsonObject.getValue("animations"))
        val all = FurnitureAnimations(byKey)
        for (kind in FurnitureKind.entries - FurnitureKind.Sink - FurnitureKind.ChristmasTree) {
            for (user in FurnitureUse.usersOf(kind)) {
                val use = all.of(kind, user)
                assertNotNull("$kind con $user", use)
                assertTrue(File(assets, use!!.asset).exists())
                assertTrue(use.intro.isNotEmpty() && use.loop.isNotEmpty())
            }
        }
    }
}
