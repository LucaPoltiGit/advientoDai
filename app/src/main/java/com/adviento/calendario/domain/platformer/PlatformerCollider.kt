package com.adviento.calendario.domain.platformer

import kotlin.math.ceil
import kotlin.math.floor

/**
 * Choques contra los bloques fijos y contra lo que se mueve (cajas, cajas frágiles, puertas y Pelusas
 * aturdidas, que se empujan y se pisan como una caja).
 */
internal class PlatformerCollider(
    private val level: PlatformerLevel,
    private val crates: List<CrateBody>,
    private val fragile: List<FragileBody>,
    private val doors: List<DoorState>,
    private val enemies: List<EnemyBody>,
) {
    private fun solidEnemy(e: EnemyBody, body: Body) =
        e !== body && e.state == EnemyState.Stunned && (body !is PlayerBody || e.solidToPlayer)

    private fun solidTile(x: Int, y: Int): Boolean {
        // Los costados del nivel son paredes; arriba y abajo, no (abajo se cae).
        if (x < 0 || x >= level.width) return true
        val tile = level.tile(x, y)
        return tile == TileType.Ground || tile == TileType.Brick
    }

    /** Lo que frena a [body] dentro de su rectángulo actual (sin contarse a sí mismo). */
    fun obstacles(body: Body): List<Obstacle> {
        val out = mutableListOf<Obstacle>()
        val x0 = floor(body.x).toInt()
        val x1 = ceil(body.right).toInt() - 1
        val y0 = floor(body.y).toInt()
        val y1 = ceil(body.bottom).toInt() - 1
        for (cy in y0..y1) for (cx in x0..x1) {
            if (solidTile(cx, cy)) out += Obstacle(cx.toFloat(), cy.toFloat(), 1f, 1f, null)
        }
        for (crate in crates) if (crate !== body && body.overlaps(crate)) out += Obstacle(crate.x, crate.y, 1f, 1f, crate)
        for (box in fragile) if (box.solid && box !== body && body.overlaps(box)) out += Obstacle(box.x, box.y, 1f, 1f, box)
        for (door in doors) if (door.solid && body.overlaps(door.x, door.top, 1f, 3f)) out += Obstacle(door.x, door.top, 1f, 3f, door)
        for (e in enemies) if (solidEnemy(e, body) && body.overlaps(e)) out += Obstacle(e.x, e.y, e.w, e.h, e)
        return out
    }

    /** Mueve en x y frena contra lo que haya. Devuelve con qué chocó, o `null`. */
    fun moveX(body: Body, dx: Float): Obstacle? {
        if (dx == 0f) return null
        body.x += dx
        var hit: Obstacle? = null
        for (o in obstacles(body)) {
            if (!body.overlaps(o)) continue
            body.x = if (dx > 0) o.x - body.w else o.right
            hit = o
        }
        if (hit != null) body.vx = 0f
        return hit
    }

    /** Mueve en y, frena contra lo que haya y apoya sobre plataformas si viene cayendo desde arriba. */
    fun moveY(body: Body, dy: Float): Obstacle? {
        val oldBottom = body.bottom
        body.y += dy
        body.onGround = false
        var hit: Obstacle? = null
        for (o in obstacles(body)) {
            if (!body.overlaps(o)) continue
            if (dy > 0) {
                body.y = o.y - body.h
                body.onGround = true
            } else {
                body.y = o.bottom
            }
            body.vy = 0f
            hit = o
        }
        if (dy > 0 && hit == null) landOnPlatform(body, oldBottom)
        return hit
    }

    private fun landOnPlatform(body: Body, oldBottom: Float) {
        val top = floor(body.bottom)
        if (oldBottom > top + 0.001f || body.bottom <= top) return
        val x0 = floor(body.x).toInt()
        val x1 = ceil(body.right).toInt() - 1
        val row = top.toInt()
        if ((x0..x1).any { level.tile(it, row) == TileType.Platform }) {
            body.y = top - body.h
            body.vy = 0f
            body.onGround = true
        }
    }

    /** `true` si hay algo para pisar justo debajo del punto (x, y). */
    fun supportAt(x: Float, y: Float): Boolean {
        val cx = floor(x).toInt()
        val cy = floor(y).toInt()
        val tile = level.tile(cx, cy)
        if (tile != TileType.Empty || cx < 0 || cx >= level.width) return true
        if (crates.any { x >= it.x && x < it.right && y >= it.y && y < it.bottom }) return true
        if (fragile.any { it.solid && x >= it.x && x < it.right && y >= it.y && y < it.bottom }) return true
        if (enemies.any { it.state == EnemyState.Stunned && x >= it.x && x < it.right && y >= it.y && y < it.bottom }) return true
        return doors.any { it.solid && x >= it.x && x < it.x + 1 && y >= it.top && y < it.top + 3 }
    }
}
