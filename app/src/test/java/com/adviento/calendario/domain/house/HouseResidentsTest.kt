package com.adviento.calendario.domain.house

import com.adviento.calendario.model.house.Facing
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.HouseState
import com.adviento.calendario.model.house.PlacedFurniture
import com.adviento.calendario.model.house.Resident
import com.adviento.calendario.model.house.RoomId
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HouseResidentsTest {

    private val room = RoomId.Bedroom

    private fun item(id: Long, kind: FurnitureKind, x: Int, y: Int, facing: Facing = Facing.Front) =
        PlacedFurniture(id, kind, room, x, y, facing)

    private fun house(vararg items: PlacedFurniture) = HouseState(placements = items.toList(), nextId = items.size + 1L)

    @Test
    fun `el camino esquiva los muebles y no corta esquinas`() {
        // Una pared de mesitas en la columna 2, salvo la última fila.
        val state = house(
            item(1, FurnitureKind.Nightstand, 2, 0),
            item(2, FurnitureKind.Fridge, 2, 1),
            item(3, FurnitureKind.Stove, 2, 2),
        )
        val blocked = HouseWalking.blocked(state, room)
        val path = checkNotNull(HouseWalking.path(room.defaultSize, blocked, Cell(0, 0), Cell(4, 0)))
        assertTrue(path.none { it in blocked })
        assertTrue(Cell(2, 3) in path)
        assertEquals(Cell(4, 0), path.last())
        // Ningún paso en diagonal pasa entre dos celdas de las que una está ocupada.
        var from = Cell(0, 0)
        for (cell in path) {
            if (cell.x != from.x && cell.y != from.y) {
                assertFalse(Cell(cell.x, from.y) in blocked)
                assertFalse(Cell(from.x, cell.y) in blocked)
            }
            from = cell
        }
    }

    @Test
    fun `no se puede ir adentro de un mueble ni a un lugar encerrado`() {
        val state = house(item(1, FurnitureKind.Bed, 0, 0))
        val blocked = HouseWalking.blocked(state, room)
        assertNull(HouseWalking.path(room.defaultSize, blocked, Cell(5, 3), Cell(0, 0)))
        assertEquals(emptyList<Cell>(), HouseWalking.path(room.defaultSize, blocked, Cell(5, 3), Cell(5, 3)))
    }

    @Test
    fun `para usar un mueble se para del lado de su frente`() {
        val bed = item(1, FurnitureKind.Bed, 4, 0)
        val path = checkNotNull(HouseWalking.routeToUse(room.defaultSize, HouseWalking.blocked(house(bed), room), Cell(0, 3), bed))
        assertEquals(2, path.last().y)
        assertTrue(path.last().x in 4..5)

        val sideways = item(1, FurnitureKind.Bed, 4, 0, Facing.Left)
        val side = checkNotNull(HouseWalking.routeToUse(room.defaultSize, HouseWalking.blocked(house(sideways), room), Cell(9, 3), sideways))
        assertEquals(3, side.last().x)
    }

    @Test
    fun `va caminando hasta el mueble y avisa al llegar`() {
        val sofa = item(7, FurnitureKind.Sofa, 6, 0)
        val residents = HouseResidents(Random(1))
        residents.enter(house(sofa), room, nearColumn = 1)
        residents.held = Resident.Dai
        assertTrue(residents.use(Resident.Dai, 7))
        val events = ArrayList<ResidentArrival>()
        repeat(600) { events += residents.update(1f / 60) }
        val dai = residents.snapshot().first { it.resident == Resident.Dai }
        assertEquals(listOf(ResidentArrival(Resident.Dai, FurnitureKind.Sofa)), events)
        assertEquals(ResidentPose.Idle, dai.pose)
        // Terminó al lado del sillón, adelante.
        assertEquals(1, dai.y.toInt())
        assertTrue(dai.x.toInt() in 6..7)
    }

    @Test
    fun `si no hay por donde llegar no se mueve`() {
        // La cama de gato queda encerrada contra la esquina por la cama y la heladera.
        val state = house(
            item(1, FurnitureKind.CatBed, 0, 0),
            item(2, FurnitureKind.Bed, 1, 0),
            item(3, FurnitureKind.Bed, 0, 1, Facing.Back),
        )
        val residents = HouseResidents(Random(1))
        residents.enter(state, room, nearColumn = 6)
        assertFalse(residents.walkTo(Resident.Pistacho, Cell(0, 0)))
        assertFalse(residents.use(Resident.Pistacho, 1))
        assertEquals(ResidentPose.Idle, residents.snapshot().first { it.resident == Resident.Pistacho }.pose)
    }

    @Test
    fun `si le ponen un mueble encima sale a una celda libre`() {
        val residents = HouseResidents(Random(1))
        residents.enter(HouseState(), room, nearColumn = 5)
        val dai = residents.snapshot().first { it.resident == Resident.Dai }
        val cell = Cell(dai.x.toInt(), dai.y.toInt())
        val state = house(item(1, FurnitureKind.Nightstand, cell.x, cell.y))
        residents.sync(state)
        val moved = residents.snapshot().first { it.resident == Resident.Dai }
        assertNotNull(moved)
        assertFalse(Cell(moved.x.toInt(), moved.y.toInt()) in HouseWalking.blocked(state, room))
    }
}
