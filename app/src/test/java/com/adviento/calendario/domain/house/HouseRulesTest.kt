package com.adviento.calendario.domain.house

import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FloorStyle
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.FurnitureSource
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
        HouseState(placements = items.toList(), nextId = (items.maxOfOrNull { it.id } ?: 0) + 1, furnished = true)

    private fun item(id: Long, kind: FurnitureKind, x: Int, y: Int, facing: Facing = Facing.Front, room: RoomId = RoomId.Bedroom) =
        PlacedFurniture(id, kind, room, x, y, facing)

    @Test
    fun `de costado ocupa las celdas al revés`() {
        assertEquals(Footprint(1, 2), HouseRules.footprint(FurnitureKind.Lounger, Facing.Front))
        assertEquals(Footprint(2, 1), HouseRules.footprint(FurnitureKind.Lounger, Facing.Left))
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
        assertFalse(HouseRules.fits(state, RoomId.Bedroom, FurnitureKind.Tv, 0, 4, Facing.Front))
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
        // Reposera de frente en la última columna: de costado ocupa 2 de ancho y se corre una a la izquierda.
        val state = house(item(1, FurnitureKind.Lounger, RoomId.Bedroom.defaultSize.columns - 1, 0))
        val turned = checkNotNull(HouseRules.rotate(state, 1)).placements.single()
        assertEquals(Facing.Left, turned.facing)
        assertEquals(RoomId.Bedroom.defaultSize.columns - 2, turned.x)
    }

    @Test
    fun `una casa guardada se acomoda si un mueble ahora ocupa más lugar`() {
        val last = RoomId.Bedroom.defaultSize.columns - 1
        // La mesada (2 de ancho) contra la pared derecha se corre una celda; lo que entra no se toca.
        val edge = house(item(1, FurnitureKind.Bed, 0, 0), item(2, FurnitureKind.Counter, last, 3))
        val settled = HouseRules.settle(edge)
        assertEquals(listOf(0, last - 1), settled.placements.map { it.x })
        assertEquals(settled, HouseRules.settle(settled))
        // Sin lugar a los costados, uno vuelve a la caja.
        val blocked = house(
            item(1, FurnitureKind.Counter, 1, 0),
            item(2, FurnitureKind.Nightstand, 0, 0),
            item(3, FurnitureKind.Sink, 2, 0),
            item(4, FurnitureKind.Stove, 3, 0),
        )
        assertEquals(listOf(2L, 3L, 4L), HouseRules.settle(blocked).placements.map { it.id })
    }

    @Test
    fun `lo apoyado va con su mueble y vuelve a la caja con el`() {
        val state = house(
            item(1, FurnitureKind.PlainCounter, 0, 0),
            item(2, FurnitureKind.Plates, 5, 0),
            item(3, FurnitureKind.Thermos, 6, 0),
            item(4, FurnitureKind.Basket, 7, 0),
        )
        val one = checkNotNull(HouseRules.putOn(state, 2, 1, 1))
        assertNull("lugar ocupado", HouseRules.putOn(one, 3, 1, 1))
        assertNull("no es chico", HouseRules.putOn(one, 4, 1, 0))
        val both = checkNotNull(HouseRules.putOn(one, 3, 1, 2))
        // Ya no ocupa el piso y el orden de dibujo lo deja después de la mesada.
        assertTrue(HouseRules.fits(both, RoomId.Bedroom, FurnitureKind.Fridge, 5, 0, Facing.Front))
        assertEquals(listOf(1L, 2L, 3L, 4L), HouseRules.drawOrder(both.placements).map { it.id })
        assertEquals(both, HouseRules.settle(both))
        assertNull(checkNotNull(HouseRules.move(both, 2, 5, 1)).placements.single { it.id == 2L }.on)
        assertEquals(listOf(4L), HouseRules.store(both, 1).placements.map { it.id })
    }

    @Test
    fun `se ponen tantos iguales como se tienen y la caja descuenta los puestos`() {
        var state = house()
        repeat(FurnitureKind.Shelf.copies) { state = checkNotNull(HouseRules.placeAnywhere(state, RoomId.Living, FurnitureKind.Shelf)) }
        assertNull(HouseRules.placeAnywhere(state, RoomId.Living, FurnitureKind.Shelf))
        val owned = mapOf(FurnitureKind.Shelf to 5, FurnitureKind.PlainCounter to 6)
        assertEquals(listOf(BoxItem(FurnitureKind.PlainCounter, 6)), HouseRules.inBox(owned, state))
    }

    @Test
    fun `la casa empieza con todos los muebles viejos y no los vuelve a poner`() {
        val start = HouseRules.settle(HouseState())
        val old = FurnitureKind.entries.filter { it.source == FurnitureSource.Old }
        assertEquals(old.toSet(), start.placements.map { it.kind }.toSet())
        assertEquals(old.size, start.placements.map { it.id }.toSet().size)
        val stored = HouseRules.store(start, start.placements.first().id)
        assertEquals(stored, HouseRules.settle(stored))
    }

    @Test
    fun `girar salta las vistas que el mueble no tiene`() {
        val state = house(item(1, FurnitureKind.CatTower, 0, 0))
        assertEquals(Facing.Back, checkNotNull(HouseRules.rotate(state, 1)).placements.single().facing)
        assertNull(HouseRules.rotate(house(item(1, FurnitureKind.AvocadoTree, 0, 0, room = RoomId.Yard)), 1))
    }

    @Test
    fun `guardar todo vacia solo ese ambiente`() {
        val bed = item(1, FurnitureKind.Bed, 0, 0)
        val kept = item(2, FurnitureKind.Fridge, 0, 0).copy(room = RoomId.Living)
        assertEquals(listOf(kept), HouseRules.storeAll(house(bed, kept), RoomId.Bedroom).placements)
    }

    @Test
    fun `guardar lo devuelve a la caja`() {
        val state = house(item(1, FurnitureKind.Bed, 0, 0))
        val owned = listOf(FurnitureKind.Bed, FurnitureKind.Nightstand)
        assertEquals(listOf(FurnitureKind.Nightstand), HouseRules.inBox(owned.associateWith { 1 }, state).map { it.kind })
        assertEquals(owned, HouseRules.inBox(owned.associateWith { 1 }, HouseRules.store(state, 1)).map { it.kind })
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
