package com.adviento.calendario.domain.game16

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlin.random.Random

/** Un clavito del tablero, en unidades del tablero. */
data class Peg(val x: Float, val y: Float)

/**
 * Tablero de la máquina de monedas: [width] x [height] unidades, clavitos en tresbolillo y [slots]
 * casilleros abajo, separados por paredes que empiezan en [dividerTop].
 */
class PachinkoBoard(
    val width: Float = 7f,
    val height: Float = 10f,
    val slots: Int = 5,
    val pegs: List<Peg> = standardPegs(7f),
    val dividerTop: Float = 8.6f,
) {
    val slotWidth: Float get() = width / slots

    /** Las paredes entre casilleros (x de cada una). */
    val dividers: List<Float> get() = (1 until slots).map { it * slotWidth }

    fun slotAt(x: Float): Int = (x / slotWidth).toInt().coerceIn(0, slots - 1)

    companion object {
        /**
         * 7 filas de clavitos en tresbolillo: las impares con 6 y las pares con 5, corridas medio lugar
         * (sin los pegados a los costados: entre la pared y el clavito no pasaría la moneda).
         */
        fun standardPegs(width: Float): List<Peg> = buildList {
            val step = width / 7f
            for (row in 0 until 7) {
                val y = 1.8f + row * 0.95f
                if (row % 2 == 0) {
                    for (i in 1..5) add(Peg(step * (i + 0.5f), y))
                } else {
                    for (i in 1..6) add(Peg(step * i, y))
                }
            }
        }
    }
}

/** Dónde está la moneda que cae y si ya llegó a un casillero. */
data class PachinkoBall(val x: Float, val y: Float, val landedSlot: Int?)

/**
 * La moneda cayendo: gravedad, rebotes contra clavitos, costados y paredes de los casilleros. El azar
 * de [random] le da un poquito de efecto en cada rebote (así nunca se queda parada sobre un clavito).
 */
class PachinkoDrop(private val board: PachinkoBoard, startX: Float, private val random: Random) {
    private var x = startX.coerceIn(RADIUS, board.width - RADIUS)
    private var y = 0.4f
    private var vx = (random.nextFloat() - 0.5f) * 0.4f
    private var vy = 0f
    private var landed: Int? = null
    private var stillFor = 0f

    val ball: PachinkoBall get() = PachinkoBall(x, y, landed)

    /** Avanza [seconds]; devuelve cuántos clavitos tocó (para el sonido). */
    fun update(seconds: Float): Int {
        if (landed != null) return 0
        var hits = 0
        var left = seconds
        while (left > 0f && landed == null) {
            val dt = minOf(STEP, left)
            left -= dt
            hits += step(dt)
        }
        return hits
    }

    private fun step(dt: Float): Int {
        vy += GRAVITY * dt
        val speed = hypot(vx, vy)
        if (speed > MAX_SPEED) {
            vx *= MAX_SPEED / speed
            vy *= MAX_SPEED / speed
        }
        x += vx * dt
        y += vy * dt
        var hits = 0
        for (peg in board.pegs) {
            val dx = x - peg.x
            val dy = y - peg.y
            val distance = sqrt(dx * dx + dy * dy)
            val reach = RADIUS + PEG_RADIUS
            if (distance >= reach || distance == 0f) continue
            val nx = dx / distance
            val ny = dy / distance
            x = peg.x + nx * reach
            y = peg.y + ny * reach
            val along = vx * nx + vy * ny
            if (along < 0f) {
                vx -= (1 + BOUNCE) * along * nx
                vy -= (1 + BOUNCE) * along * ny
                // Un poco de efecto al costado: si cae justo arriba, igual se va para un lado.
                val nudge = (random.nextFloat() - 0.5f) * NUDGE + if (abs(nx) < 0.15f) (if (random.nextBoolean()) 0.6f else -0.6f) else 0f
                vx += nudge
                hits++
            }
        }
        if (x < RADIUS) {
            x = RADIUS
            vx = abs(vx) * WALL_BOUNCE
        } else if (x > board.width - RADIUS) {
            x = board.width - RADIUS
            vx = -abs(vx) * WALL_BOUNCE
        }
        if (y > board.dividerTop) {
            for (wall in board.dividers) {
                if (abs(x - wall) < RADIUS) {
                    x = if (x < wall) wall - RADIUS else wall + RADIUS
                    vx = -vx * WALL_BOUNCE
                }
            }
        }
        if (y >= board.height - RADIUS) {
            landed = board.slotAt(x)
        }
        // Por las dudas: si casi no se mueve un rato (atascada), un empujón.
        stillFor = if (hypot(vx, vy) < 0.3f) stillFor + dt else 0f
        if (stillFor > 0.5f) {
            vx += if (random.nextBoolean()) 1.5f else -1.5f
            stillFor = 0f
        }
        return hits
    }

    companion object {
        const val RADIUS = 0.26f
        const val PEG_RADIUS = 0.09f
        private const val GRAVITY = 14f
        private const val MAX_SPEED = 9f
        private const val BOUNCE = 0.45f
        private const val WALL_BOUNCE = 0.5f
        private const val NUDGE = 0.8f
        private const val STEP = 1f / 240f
    }
}
