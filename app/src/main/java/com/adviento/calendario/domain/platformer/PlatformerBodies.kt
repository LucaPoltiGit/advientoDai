package com.adviento.calendario.domain.platformer

private const val EPS = 1e-4f

/** Rectángulo que frena el paso; [owner] dice qué es (caja, puerta…) o `null` si es un bloque fijo. */
internal class Obstacle(val x: Float, val y: Float, val w: Float, val h: Float, val owner: Any?) {
    val right get() = x + w
    val bottom get() = y + h
}

/** Algo que se mueve y choca. Posición = esquina de arriba a la izquierda, en bloques. */
internal open class Body(var x: Float, var y: Float, val w: Float, val h: Float) {
    var vx = 0f
    var vy = 0f
    var onGround = false
    val right get() = x + w
    val bottom get() = y + h
    val centerX get() = x + w / 2f

    fun overlaps(o: Obstacle) = x < o.right - EPS && right > o.x + EPS && y < o.bottom - EPS && bottom > o.y + EPS
    fun overlaps(b: Body) = x < b.right - EPS && right > b.x + EPS && y < b.bottom - EPS && bottom > b.y + EPS
    fun overlaps(ox: Float, oy: Float, ow: Float, oh: Float) =
        x < ox + ow - EPS && right > ox + EPS && y < oy + oh - EPS && bottom > oy + EPS
}

internal class PlayerBody(x: Float, y: Float, w: Float, h: Float) : Body(x, y, w, h) {
    var facingRight = true
    var coyote = 0f
    var jumpBuffer = 0f
    var jumpHeld = false
    var attackTimer = 0f
    var hurtTimer = 0f
    var invulnerable = 0f
    var pushing = false
    var idleTime = 0f
    var pose = Pose.Idle
    var poseTime = 0f
    val hitThisAttack = mutableSetOf<Any>()
}

internal class CrateBody(val startX: Float, val startY: Float) : Body(startX, startY, 1f, 1f)

internal class FragileBody(x: Float, y: Float) : Body(x, y, 1f, 1f) {
    /** `null` entera; si no, segundos desde que se rompió. */
    var breakTime: Float? = null
    val solid get() = breakTime == null
}

internal class EnemyBody(val startX: Float, val startY: Float, size: Float) : Body(startX, startY, size, size) {
    var facingRight = false
    var state = EnemyState.Walking
    var stateTime = 0f

    /**
     * Aturdida es un bloque: se empuja y se pisa. Si el personaje estaba encima de ella al aturdirla,
     * no lo es para él hasta que se separan (si no, lo sacaría de golpe para arriba).
     */
    var solidToPlayer = false
}

internal class DoorState(val cell: Cell, val color: SwitchColor) {
    var openness = 0f
    val x get() = cell.x.toFloat()
    val top get() = (cell.y - 2).toFloat()
    val solid get() = openness < 0.6f
}

internal class ButtonState(val cell: Cell, val color: SwitchColor) {
    var pressed = false
}

internal class CheckpointState(val cell: Cell) {
    var active = false
}

internal class CoinState(val cell: Cell) {
    /** `null` sin agarrar; si no, el momento del juego (en segundos) en que se agarró. */
    var collectedAt: Float? = null
}
