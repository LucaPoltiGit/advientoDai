package com.adviento.calendario.domain.game16

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlin.random.Random

/** Un clavito del tablero, en unidades del tablero. */
data class Peg(val x: Float, val y: Float)

/** Una rampita contra un costado: baja desde la pared en ([x0], [y0]) hasta la punta en ([x1], [y1]). */
data class Ramp(val x0: Float, val y0: Float, val x1: Float, val y1: Float)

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
    val ramps: List<Ramp> = standardRamps(7f),
) {
    val slotWidth: Float get() = width / slots

    /** Las paredes entre casilleros (x de cada una). */
    val dividers: List<Float> get() = (1 until slots).map { it * slotWidth }

    fun slotAt(x: Float): Int = (x / slotWidth).toInt().coerceIn(0, slots - 1)

    companion object {
        private const val ROWS = 7
        private const val FIRST_ROW = 1.8f
        private const val ROW_GAP = 0.95f
        private const val RAMP_WIDTH = 0.55f
        private const val RAMP_DROP = 0.35f

        /**
         * Rampitas en los costados, en las filas donde el primer clavito queda lejos de la pared: sin
         * ellas, una moneda soltada en el borde caía derecho hasta abajo.
         */
        fun standardRamps(width: Float): List<Ramp> = (0 until ROWS step 2).flatMap { row ->
            val y = FIRST_ROW + row * ROW_GAP
            listOf(
                Ramp(0f, y - RAMP_DROP, RAMP_WIDTH, y),
                Ramp(width, y - RAMP_DROP, width - RAMP_WIDTH, y),
            )
        }

        /**
         * 7 filas de clavitos en tresbolillo: las impares con 6 y las pares con 5, corridas medio lugar
         * (sin los pegados a los costados: entre la pared y el clavito no pasaría la moneda).
         */
        fun standardPegs(width: Float): List<Peg> = buildList {
            val step = width / 7f
            for (row in 0 until ROWS) {
                val y = FIRST_ROW + row * ROW_GAP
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
        for (ramp in board.ramps) if (bounce(ramp)) hits++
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

    /** Choque con una rampita; devuelve si la tocó de golpe (para el sonido). */
    private fun bounce(ramp: Ramp): Boolean {
        val rx = ramp.x1 - ramp.x0
        val ry = ramp.y1 - ramp.y0
        val t = (((x - ramp.x0) * rx + (y - ramp.y0) * ry) / (rx * rx + ry * ry)).coerceIn(0f, 1f)
        val dx = x - (ramp.x0 + rx * t)
        val dy = y - (ramp.y0 + ry * t)
        val distance = hypot(dx, dy)
        if (distance >= RADIUS || distance == 0f) return false
        val nx = dx / distance
        val ny = dy / distance
        x += nx * (RADIUS - distance)
        y += ny * (RADIUS - distance)
        val along = vx * nx + vy * ny
        if (along >= 0f) return false
        vx -= (1 + BOUNCE) * along * nx
        vy -= (1 + BOUNCE) * along * ny
        val hard = along < -RAMP_HIT_SPEED
        // Sale de la rampa con un envión distinto cada vez: no termina siempre en el mismo casillero.
        if (hard) vx += (if (nx > 0f) 1f else -1f) * random.nextFloat() * RAMP_KICK
        return hard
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
        private const val RAMP_HIT_SPEED = 1f
        private const val RAMP_KICK = 2f
    }
}
