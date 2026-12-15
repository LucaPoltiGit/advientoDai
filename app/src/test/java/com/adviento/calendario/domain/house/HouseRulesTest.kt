package com.adviento.calendario.domain.house

import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.HouseState
import com.adviento.calendario.model.house.PlacedFurniture
import com.adviento.calendario.model.house.RoomId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import com.adviento.calendario.model.house.RoomSize
import org.junit.Assert.assertNotNull
import org.junit.Test

class HouseRulesTest {

    private fun house(vararg items: PlacedFurniture) =
        HouseState(placements = items.toList(), nextId = (items.maxOfOrNull { it.id } ?: 0) + 1)

    private fun item(id: Long, kind: FurnitureKind, x: Int, y: Int, facing: Facing = Facing.Front, room: RoomId = RoomId.Bedroom) =
        PlacedFurniture(id, kind, room, x, y, facing)

    @Test
    fun `de costado ocupa las celdas al revés`() {
        assertEquals(Footprint(1, 2), HouseRules.footprint(FurnitureKind.Toilet, Facing.Front))
        assertEquals(Footprint(2, 1), HouseRules.footprint(FurnitureKind.Toilet, Facing.Left))
    }

    @Test
    fun `no se sale de la cuadrícula ni pisa a otro`() {
        val state = house(item(1, FurnitureKind.Bed, 0, 0))
        assertFalse(HouseRules.fits(state, RoomId.Bedroom, FurnitureKind.Nightstand, 1, 1, Facing.Front))
        assertTrue(HouseRules.fits(state, RoomId.Bedroom, FurnitureKind.Nightstand, 2, 0, Facing.Front))
        assertFalse(HouseRules.fits(state, RoomId.Bedroom, FurnitureKind.Bed, RoomId.Bedroom.defaultSize.columns - 1, 0, Facing.Front))
        assertFalse(HouseRules.fits(state, RoomId.Bedroom, FurnitureKind.Bed, 0, RoomId.Bedroom.defaultSize.rows - 1, Facing.Front))
        // El mismo mueble, al moverse, no choca consigo.
        assertTrue(HouseRules.fits(state, RoomId.Bedroom, FurnitureKind.Bed, 1, 0, Facing.Front, ignoreId = 1))
    }

    @Test
    fun `lo de otro ambiente no molesta`() {
        val state = house(item(1, FurnitureKind.Bed, 0, 0, room = RoomId.Living))
        assertTrue(HouseRules.fits(state, RoomId.Bedroom, FurnitureKind.Nightstand, 0, 0, Facing.Front))
    }

    @Test
    fun `la tele va en la pared, arriba de un mueble, pero no arriba de otra cosa de la pared`() {
        val state = house(item(1, FurnitureKind.Bookcase, 0, 0))
        assertTrue(HouseRules.fits(state, RoomId.Bedroom, FurnitureKind.Tv, 0, 0, Facing.Front))
        assertFalse(HouseRules.fits(state, RoomId.Bedroom, FurnitureKind.Tv, 0, 1, Facing.Front))
        assertFalse(HouseRules.fits(state, RoomId.Bedroom, FurnitureKind.Tv, 0, 0, Facing.Left))
    }

    @Test
    fun `poner busca el primer lugar libre y no repite muebles`() {
        val state = house(item(1, FurnitureKind.Bed, 0, 0))
        val next = HouseRules.placeAnywhere(state, RoomId.Bedroom, FurnitureKind.Nightstand)
        val placed = checkNotNull(next).placements.last()
        assertEquals(2 to 0, placed.x to placed.y)
        assertEquals(2L, placed.id)
        assertNull(HouseRules.placeAnywhere(next, RoomId.Bedroom, FurnitureKind.Nightstand))
    }

    @Test
    fun `si no entra en el ambiente no se pone`() {
        // La pileta (3 x 3) no entra en un baño con una cosa chica cada 3 columnas en la fila del medio.
        var state = HouseState()
        val small = listOf(FurnitureKind.Nightstand, FurnitureKind.Sink, FurnitureKind.Fridge, FurnitureKind.Stove, FurnitureKind.Washer)
        for ((i, x) in (2 until RoomId.Bathroom.defaultSize.columns step 3).withIndex()) {
            state = state.copy(placements = state.placements + item(i + 1L, small[i], x, 1, room = RoomId.Bathroom), nextId = i + 2L)
        }
        assertNull(HouseRules.placeAnywhere(state, RoomId.Bathroom, FurnitureKind.Pool))
    }

    @Test
    fun `poner cerca de una columna elige el lugar libre más cercano a ella`() {
        val placed = checkNotNull(HouseRules.placeAnywhere(HouseState(), RoomId.Living, FurnitureKind.Nightstand, nearColumn = 8))
            .placements.single()
        assertEquals(8 to 0, placed.x to placed.y)
        // Uno de 2 de ancho queda centrado en esa columna (de 7 a 8 o de 8 a 9).
        val bed = checkNotNull(HouseRules.placeAnywhere(HouseState(), RoomId.Living, FurnitureKind.Bed, nearColumn = 8))
            .placements.single()
        assertTrue(bed.x in 7..8)
    }

    @Test
    fun `mover a un lugar ocupado no hace nada`() {
        val state = house(item(1, FurnitureKind.Bed, 0, 0), item(2, FurnitureKind.Nightstand, 3, 0))
        assertNull(HouseRules.move(state, 2, 1, 1))
        assertEquals(4, checkNotNull(HouseRules.move(state, 2, 4, 3)).placements.single { it.id == 2L }.x)
    }

    @Test
    fun `girar contra la pared de la derecha lo corre para que entre`() {
        // Inodoro de frente en la última columna: de costado ocupa 2 de ancho y se corre una a la izquierda.
        val state = house(item(1, FurnitureKind.Toilet, RoomId.Bedroom.defaultSize.columns - 1, 0))
        val turned = checkNotNull(HouseRules.rotate(state, 1)).placements.single()
        assertEquals(Facing.Left, turned.facing)
        assertEquals(RoomId.Bedroom.defaultSize.columns - 2, turned.x)
    }

    @Test
    fun `girar salta las vistas que el mueble no tiene`() {
        val state = house(item(1, FurnitureKind.CatTower, 0, 0))
        assertEquals(Facing.Back, checkNotNull(HouseRules.rotate(state, 1)).placements.single().facing)
        assertNull(HouseRules.rotate(house(item(1, FurnitureKind.AvocadoTree, 0, 0, room = RoomId.Yard)), 1))
    }

    @Test
    fun `guardar lo devuelve a la caja`() {
        val state = house(item(1, FurnitureKind.Bed, 0, 0))
        val owned = listOf(FurnitureKind.Bed, FurnitureKind.Nightstand)
        assertEquals(listOf(FurnitureKind.Nightstand), HouseRules.inBox(owned, state))
        assertEquals(owned, HouseRules.inBox(owned, HouseRules.store(state, 1)))
    }

    @Test
    fun `cada ambiente arranca con su piso y se puede cambiar`() {
        val state = HouseState()
        assertEquals(FloorStyle.Grass, state.floorOf(RoomId.Yard))
        assertEquals(FloorStyle.Stone, HouseRules.setFloor(state, RoomId.Yard, FloorStyle.Stone).floorOf(RoomId.Yard))
    }

    @Test
    fun `se dibuja lo de la pared primero y después de atrás hacia adelante`() {
        val front = item(1, FurnitureKind.Nightstand, 0, 3)
        val back = item(2, FurnitureKind.Bed, 2, 0)
        val tv = item(3, FurnitureKind.Tv, 5, 0)
        assertEquals(listOf(3L, 2L, 1L), HouseRules.drawOrder(listOf(front, back, tv)).map { it.id })
    }

    @Test
    fun `todos los muebles entran en algún ambiente`() {
        for (kind in FurnitureKind.entries) {
            assertTrue(kind.name, RoomId.entries.any { HouseRules.placeAnywhere(HouseState(), it, kind) != null })
        }
    }

    @Test
    fun `un ambiente se agranda y se achica entre el minimo y el maximo`() {
        val big = HouseRules.resize(HouseState(), RoomId.Bedroom, RoomSize(99, 99))!!
        assertEquals(RoomSize(RoomSize.MAX_COLUMNS, RoomSize.MAX_ROWS), big.sizeOf(RoomId.Bedroom))
        assertEquals(RoomId.Living.defaultSize, big.sizeOf(RoomId.Living))
        val small = HouseRules.resize(big, RoomId.Bedroom, RoomSize(1, 1))!!
        assertEquals(RoomSize(RoomSize.MIN_COLUMNS, RoomSize.MIN_ROWS), small.sizeOf(RoomId.Bedroom))
        assertNull(HouseRules.resize(small, RoomId.Bedroom, RoomSize(1, 1)))
    }

    @Test
    fun `no se achica si un mueble quedaria afuera`() {
        val size = RoomId.Bedroom.defaultSize
        val state = house(item(1, FurnitureKind.Nightstand, size.columns - 1, 0))
        assertNull(HouseRules.resize(state, RoomId.Bedroom, size.copy(columns = size.columns - 1)))
        assertNotNull(HouseRules.resize(state, RoomId.Bedroom, size.copy(rows = size.rows - 1)))
    }
}
