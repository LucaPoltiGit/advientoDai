package com.adviento.calendario.domain.house

import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.HouseState
import com.adviento.calendario.model.house.Resident
import com.adviento.calendario.model.house.RoomId
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

enum class ResidentPose { Idle, Walk }

/** Cómo está un habitante: [x] e [y] en celdas (el centro de la celda (2, 1) es (2,5; 1,5)). */
data class ResidentSnapshot(
    val resident: Resident,
    val x: Float,
    val y: Float,
    val facingRight: Boolean,
    val pose: ResidentPose,
    val poseTime: Float,
)

/** [resident] llegó al mueble [kind] que se le pidió que usara. */
data class ResidentArrival(val resident: Resident, val kind: FurnitureKind)

/**
 * Dai, Pistacho y Almendra caminando por el ambiente que se ve. Se les puede pedir que vayan a una
 * celda o hasta un mueble (al llegar avisan, y ahí se abre su animación). Mientras nadie les pide nada,
 * cada tanto pasean solos.
 */
class HouseResidents(private val random: Random = Random.Default) {

    private class Walker(val resident: Resident) {
        var x = 0.5f
        var y = 0.5f
        var facingRight = true
        var path: List<Cell> = emptyList()
        var target: Long? = null
        var pose = ResidentPose.Idle
        var poseTime = 0f
        var idleFor = 0f
        var nextWander = 0f
        val cell get() = Cell(x.toInt(), y.toInt())
    }

    private val walkers = Resident.entries.map { Walker(it) }
    private var state = HouseState()
    private var room: RoomId = RoomId.Bedroom
    private val size get() = state.sizeOf(room)
    private var blocked: Set<Cell> = emptySet()

    /** Los que ya estaban al lado del mueble que se les pidió: avisan en el próximo paso. */
    private val pendingArrivals = ArrayList<Walker>()

    /** Quién no pasea solo (el que está elegido). */
    var held: Resident? = null

    /** Los pone a todos en [room], en celdas libres cerca de la columna [nearColumn]. */
    fun enter(state: HouseState, room: RoomId, nearColumn: Int) {
        this.state = state
        this.room = room
        blocked = HouseWalking.blocked(state, room)
        val taken = HashSet<Cell>()
        val offsets = listOf(0, -2, 2, -1, 1, -3, 3)
        for ((i, walker) in walkers.withIndex()) {
            val near = Cell((nearColumn + offsets[i % offsets.size]).coerceIn(0, size.columns - 1), size.rows - 1 - i % 2)
            val cell = HouseWalking.nearestFree(size, blocked + taken, near) ?: HouseWalking.nearestFree(size, blocked, near) ?: near
            taken.add(cell)
            walker.place(cell)
            walker.path = emptyList()
            walker.target = null
            walker.setPose(ResidentPose.Idle)
            walker.nextWander = randomWanderDelay(walker.resident)
        }
        pendingArrivals.clear()
    }

    /**
     * La casa cambió (se puso, movió o guardó un mueble): quien quedó adentro de un mueble sale a la
     * celda libre más cercana y los que caminaban rehacen el camino.
     */
    fun sync(state: HouseState) {
        this.state = state
        blocked = HouseWalking.blocked(state, room)
        for (walker in walkers) {
            if (walker.cell in blocked || !HouseWalking.inside(size, walker.cell)) {
                HouseWalking.nearestFree(size, blocked, walker.cell)?.let { walker.place(it) }
                walker.path = emptyList()
                walker.setPose(ResidentPose.Idle)
            }
            val target = walker.target
            if (target != null && state.placements.none { it.id == target && it.room == room }) {
                walker.target = null
            }
            if (walker.path.isNotEmpty()) {
                val goal = walker.path.last()
                walker.path = HouseWalking.path(size, blocked, walker.cell, goal) ?: emptyList()
                if (walker.path.isEmpty() && walker.pose == ResidentPose.Walk) walker.setPose(ResidentPose.Idle)
            }
        }
    }

    fun walkTo(resident: Resident, cell: Cell): Boolean {
        val walker = walker(resident)
        walker.target = null
        val path = HouseWalking.path(size, blocked, walker.cell, cell)
        if (path == null) return false
        walker.go(path)
        return true
    }

    /** Va hasta el mueble [itemId] para usarlo; `false` si no hay por dónde llegar. */
    fun use(resident: Resident, itemId: Long): Boolean {
        val walker = walker(resident)
        val item = state.placements.find { it.id == itemId && it.room == room } ?: return false
        val path = HouseWalking.routeToUse(size, blocked, walker.cell, item)
        if (path == null) {
            walker.target = null
            return false
        }
        walker.target = itemId
        walker.go(path)
        return true
    }

    /** Avanza [seconds]; devuelve quiénes llegaron al mueble que se les pidió. */
    fun update(seconds: Float): List<ResidentArrival> {
        val events = ArrayList<ResidentArrival>()
        for (walker in pendingArrivals) arrive(walker, events)
        pendingArrivals.clear()
        for (walker in walkers) {
            walker.poseTime += seconds
            if (walker.path.isNotEmpty()) {
                step(walker, seconds, events)
            } else if (walker.pose == ResidentPose.Idle && walker.resident != held) {
                walker.idleFor += seconds
                if (walker.idleFor >= walker.nextWander) wander(walker)
            }
        }
        return events
    }

    fun snapshot(): List<ResidentSnapshot> = walkers.map {
        ResidentSnapshot(it.resident, it.x, it.y, it.facingRight, it.pose, it.poseTime)
    }

    private fun step(walker: Walker, seconds: Float, events: MutableList<ResidentArrival>) {
        var budget = speed(walker.resident) * seconds
        while (budget > 0f && walker.path.isNotEmpty()) {
            val next = walker.path.first()
            val tx = next.x + 0.5f
            val ty = next.y + 0.5f
            val dx = tx - walker.x
            val dy = ty - walker.y
            val distance = hypot(dx, dy)
            if (abs(dx) > 0.01f) walker.facingRight = dx > 0
            if (distance <= budget) {
                walker.x = tx
                walker.y = ty
                walker.path = walker.path.drop(1)
                budget -= distance
            } else {
                walker.x += dx / distance * budget
                walker.y += dy / distance * budget
                budget = 0f
            }
        }
        if (walker.path.isEmpty()) arrive(walker, events)
    }

    private fun arrive(walker: Walker, events: MutableList<ResidentArrival>) {
        val item = walker.target?.let { id -> state.placements.find { it.id == id && it.room == room } }
        walker.target = null
        walker.setPose(ResidentPose.Idle)
        if (item == null) return
        val f = HouseRules.footprint(item)
        val centerX = item.x + f.width / 2f
        if (abs(centerX - walker.x) > 0.1f) walker.facingRight = centerX > walker.x
        events.add(ResidentArrival(walker.resident, item.kind))
    }

    private fun wander(walker: Walker) {
        walker.idleFor = 0f
        walker.nextWander = randomWanderDelay(walker.resident)
        if (random.nextFloat() > WANDER_CHANCE) return
        val from = walker.cell
        repeat(8) {
            val cell = Cell(
                (from.x + random.nextInt(-WANDER_RADIUS, WANDER_RADIUS + 1)).coerceIn(0, size.columns - 1),
                random.nextInt(size.rows),
            )
            val path = HouseWalking.path(size, blocked, from, cell)
            if (!path.isNullOrEmpty()) {
                walker.go(path)
                return
            }
        }
    }

    private fun Walker.place(cell: Cell) {
        x = cell.x + 0.5f
        y = cell.y + 0.5f
    }

    private fun Walker.go(newPath: List<Cell>) {
        path = newPath
        idleFor = 0f
        if (newPath.isNotEmpty()) setPose(ResidentPose.Walk) else setPose(ResidentPose.Idle)
        // Ya estaba al lado: llega sin caminar.
        if (newPath.isEmpty() && target != null) pendingArrivals.add(this)
    }

    private fun Walker.setPose(newPose: ResidentPose) {
        if (pose != newPose) poseTime = 0f
        pose = newPose
        if (newPose != ResidentPose.Idle) idleFor = 0f
    }

    private fun walker(resident: Resident) = walkers.first { it.resident == resident }

    private fun speed(resident: Resident) = if (resident.isCat) CAT_SPEED else PERSON_SPEED

    private fun randomWanderDelay(resident: Resident) =
        (if (resident.isCat) 3f else 6f) + random.nextFloat() * 5f

    companion object {
        /** Celdas por segundo. */
        const val PERSON_SPEED = 1.7f
        const val CAT_SPEED = 2.3f

        private const val WANDER_CHANCE = 0.6f
        private const val WANDER_RADIUS = 3
    }
}
