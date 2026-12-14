package com.adviento.calendario.domain.house

import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.HouseState
import com.adviento.calendario.model.house.Resident
import com.adviento.calendario.model.house.RoomId
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

enum class ResidentPose { Idle, Walk, Use }

/** Qué dice el globito arriba de un habitante. */
sealed interface ResidentBubble {
    /** Está usando un mueble. */
    data class Using(val kind: FurnitureKind) : ResidentBubble

    /** No hay forma de llegar a donde se pidió. */
    data object CantReach : ResidentBubble
}

/**
 * Cómo está un habitante: [x] e [y] en celdas (el centro de la celda (2, 1) es (2,5; 1,5)).
 * [bubbleId] cambia con cada globito nuevo (para animarlo desde el principio).
 */
data class ResidentSnapshot(
    val resident: Resident,
    val x: Float,
    val y: Float,
    val facingRight: Boolean,
    val pose: ResidentPose,
    val poseTime: Float,
    val bubble: ResidentBubble?,
    val bubbleId: Long,
    val bubbleTime: Float,
)

/** Algo que pasó en el último paso (para los sonidos). */
sealed interface ResidentEvent {
    data class Used(val resident: Resident, val kind: FurnitureKind) : ResidentEvent
    data class CantReach(val resident: Resident) : ResidentEvent
}

/**
 * Dai, Pistacho y Almendra caminando por el ambiente que se ve. Se les puede pedir que vayan a una
 * celda o que usen un mueble (van caminando y lo usan un rato, con un globito). Mientras nadie les pide
 * nada, cada tanto pasean solos; los gatos a veces van solos a usar algo.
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
        var bubble: ResidentBubble? = null
        var bubbleId = 0L
        var bubbleTime = 0f
        var idleFor = 0f
        var nextWander = 0f
        val cell get() = Cell(x.toInt(), y.toInt())
    }

    private val walkers = Resident.entries.map { Walker(it) }
    private var state = HouseState()
    private var room: RoomId = RoomId.Bedroom
    private var blocked: Set<Cell> = emptySet()
    private var bubbles = 0L

    /** Los que ya estaban al lado del mueble que se les pidió: lo usan en el próximo paso. */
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
            val near = Cell((nearColumn + offsets[i % offsets.size]).coerceIn(0, room.columns - 1), room.rows - 1 - i % 2)
            val cell = HouseWalking.nearestFree(room, blocked + taken, near) ?: HouseWalking.nearestFree(room, blocked, near) ?: near
            taken.add(cell)
            walker.place(cell)
            walker.path = emptyList()
            walker.target = null
            walker.bubble = null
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
            if (walker.cell in blocked) {
                HouseWalking.nearestFree(room, blocked, walker.cell)?.let { walker.place(it) }
                walker.path = emptyList()
                walker.setPose(ResidentPose.Idle)
            }
            val target = walker.target
            if (target != null && state.placements.none { it.id == target && it.room == room }) {
                walker.target = null
                if (walker.pose == ResidentPose.Use) walker.stopUsing()
            }
            if (walker.path.isNotEmpty()) {
                val goal = walker.path.last()
                walker.path = HouseWalking.path(room, blocked, walker.cell, goal) ?: emptyList()
                if (walker.path.isEmpty() && walker.pose == ResidentPose.Walk) walker.setPose(ResidentPose.Idle)
            }
        }
    }

    fun walkTo(resident: Resident, cell: Cell): Boolean {
        val walker = walker(resident)
        walker.target = null
        if (walker.pose == ResidentPose.Use) walker.stopUsing()
        val path = HouseWalking.path(room, blocked, walker.cell, cell)
        if (path == null) {
            walker.say(ResidentBubble.CantReach)
            return false
        }
        walker.go(path)
        return true
    }

    /** Va hasta el mueble [itemId] y lo usa. */
    fun use(resident: Resident, itemId: Long): Boolean {
        val walker = walker(resident)
        val item = state.placements.find { it.id == itemId && it.room == room } ?: return false
        if (walker.pose == ResidentPose.Use) walker.stopUsing()
        val path = HouseWalking.routeToUse(room, blocked, walker.cell, item)
        if (path == null) {
            walker.target = null
            walker.say(ResidentBubble.CantReach)
            return false
        }
        walker.target = itemId
        walker.go(path)
        return true
    }

    /** Avanza [seconds]; devuelve lo que pasó (para los sonidos). */
    fun update(seconds: Float): List<ResidentEvent> {
        val events = ArrayList<ResidentEvent>()
        for (walker in pendingArrivals) arrive(walker, events)
        pendingArrivals.clear()
        for (walker in walkers) {
            walker.poseTime += seconds
            if (walker.bubble != null) {
                walker.bubbleTime += seconds
                val limit = if (walker.bubble is ResidentBubble.CantReach) CANT_REACH_SECONDS else USE_SECONDS
                if (walker.bubbleTime > limit) {
                    walker.bubble = null
                    if (walker.pose == ResidentPose.Use) walker.stopUsing()
                }
            }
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
        ResidentSnapshot(it.resident, it.x, it.y, it.facingRight, it.pose, it.poseTime, it.bubble, it.bubbleId, it.bubbleTime)
    }

    private fun step(walker: Walker, seconds: Float, events: MutableList<ResidentEvent>) {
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

    private fun arrive(walker: Walker, events: MutableList<ResidentEvent>) {
        val item = walker.target?.let { id -> state.placements.find { it.id == id && it.room == room } }
        walker.target = null
        if (item == null) {
            walker.setPose(ResidentPose.Idle)
            return
        }
        val f = HouseRules.footprint(item)
        val centerX = item.x + f.width / 2f
        if (abs(centerX - walker.x) > 0.1f) walker.facingRight = centerX > walker.x
        walker.setPose(ResidentPose.Use)
        walker.say(ResidentBubble.Using(item.kind))
        events.add(ResidentEvent.Used(walker.resident, item.kind))
    }

    private fun wander(walker: Walker) {
        walker.idleFor = 0f
        walker.nextWander = randomWanderDelay(walker.resident)
        if (walker.resident.isCat && random.nextFloat() < CAT_USE_CHANCE) {
            val options = state.placements.filter { it.room == room && it.kind in CatFavorites }
            if (options.isNotEmpty()) {
                val item = options[random.nextInt(options.size)]
                HouseWalking.routeToUse(room, blocked, walker.cell, item)?.let { path ->
                    walker.target = item.id
                    walker.go(path)
                    return
                }
            }
        }
        if (random.nextFloat() > WANDER_CHANCE) return
        val from = walker.cell
        repeat(8) {
            val cell = Cell(
                (from.x + random.nextInt(-WANDER_RADIUS, WANDER_RADIUS + 1)).coerceIn(0, room.columns - 1),
                random.nextInt(room.rows),
            )
            val path = HouseWalking.path(room, blocked, from, cell)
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
        if (newPath.isNotEmpty()) setPose(ResidentPose.Walk) else if (pose != ResidentPose.Use) setPose(ResidentPose.Idle)
        // Ya estaba al lado: lo usa sin caminar.
        if (newPath.isEmpty() && target != null) pendingArrivals.add(this)
    }

    private fun Walker.setPose(newPose: ResidentPose) {
        if (pose != newPose) poseTime = 0f
        pose = newPose
        if (newPose != ResidentPose.Idle) idleFor = 0f
    }

    private fun Walker.say(newBubble: ResidentBubble) {
        bubble = newBubble
        bubbleId = ++bubbles
        bubbleTime = 0f
    }

    private fun Walker.stopUsing() {
        bubble = null
        setPose(ResidentPose.Idle)
    }

    private fun walker(resident: Resident) = walkers.first { it.resident == resident }

    private fun speed(resident: Resident) = if (resident.isCat) CAT_SPEED else PERSON_SPEED

    private fun randomWanderDelay(resident: Resident) =
        (if (resident.isCat) 3f else 6f) + random.nextFloat() * 5f

    companion object {
        /** Celdas por segundo. */
        const val PERSON_SPEED = 1.7f
        const val CAT_SPEED = 2.3f

        /** Cuánto dura el globito de usar un mueble (y el uso) y el de "no llego". */
        const val USE_SECONDS = 4f
        const val CANT_REACH_SECONDS = 2f

        private const val WANDER_CHANCE = 0.6f
        private const val WANDER_RADIUS = 3
        private const val CAT_USE_CHANCE = 0.25f

        /** Lo que los gatos van a usar solos cuando pasean. */
        val CatFavorites = setOf(
            FurnitureKind.CatBed, FurnitureKind.CatBowls, FurnitureKind.CatTower, FurnitureKind.Sofa,
            FurnitureKind.Armchair, FurnitureKind.EggChair, FurnitureKind.Bed, FurnitureKind.Lounger,
        )
    }
}
