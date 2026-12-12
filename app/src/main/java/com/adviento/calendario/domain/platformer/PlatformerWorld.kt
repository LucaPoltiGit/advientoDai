package com.adviento.calendario.domain.platformer

import com.adviento.calendario.domain.platformer.PlatformerTuning as T
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Un nivel en juego: avanza con [update] a paso fijo y se dibuja con [snapshot].
 * Sin Android: se prueba con tests.
 */
class PlatformerWorld(private val level: PlatformerLevel, private val character: PlatformerCharacter) {
    private val player = PlayerBody(0f, 0f, character.bodyWidth, character.bodyHeight)
    private val crates = level.crates.map { CrateBody(it.x.toFloat(), it.y.toFloat()) }
    private val fragile = level.fragileCrates.map { FragileBody(it.x.toFloat(), it.y.toFloat()) }
    private val doors = level.doors.map { DoorState(it.cell, it.color) }
    private val buttons = level.buttons.map { ButtonState(it.cell, it.color) }
    private val checkpoints = level.checkpoints.map { CheckpointState(it) }
    private val enemies = level.enemies.map { spawnEnemy(it) }
    private val coins = level.coins.map { CoinState(it) }
    private val collider = PlatformerCollider(level, crates, fragile, doors, enemies)
    private val effects = ArrayDeque<EffectView>()

    private var respawn = level.start
    private var hearts = T.HEARTS
    private var time = 0f
    private var wonTime: Float? = null
    private var accumulator = 0f
    private var lastInput = PlatformerInput()

    init {
        placePlayer(level.start)
    }

    private fun spawnEnemy(cell: Cell): EnemyBody {
        val size = T.ENEMY_SIZE
        return EnemyBody(cell.x + (1 - size) / 2, cell.y + 1 - size, size)
    }

    private fun placePlayer(cell: Cell) {
        // Centrado en la celda, pero sin meterse en la pared del costado del nivel.
        player.x = (cell.x + 0.5f - player.w / 2).coerceIn(0f, level.width - player.w)
        player.y = cell.y + 1f - player.h
        player.vx = 0f
        player.vy = 0f
    }

    /** Avanza [seconds] segundos (a pasos fijos, así la física no depende de los cuadros por segundo). */
    fun update(seconds: Float, input: PlatformerInput) {
        accumulator = min(accumulator + seconds, 0.1f)
        while (accumulator >= T.STEP) {
            step(input)
            accumulator -= T.STEP
        }
    }

    private fun step(input: PlatformerInput) {
        val dt = T.STEP
        time += dt
        val pressedJump = input.jump && !lastInput.jump
        val pressedAttack = input.attack && !lastInput.attack
        lastInput = input
        val won = wonTime
        if (won != null) {
            wonTime = won + dt
            player.vx = 0f
            fall(player, dt)
            updatePose(dt)
            return
        }
        updatePlayer(input, pressedJump, pressedAttack, dt)
        crates.forEach { fall(it, dt) }
        fragile.forEach { box -> box.breakTime = box.breakTime?.plus(dt) }
        enemies.forEach { updateEnemy(it, dt) }
        updateSwitches(dt)
        touchThings()
        if (player.y > level.height + 3) fellOut()
        crates.forEach { if (it.y > level.height + 3) resetCrate(it) }
        enemies.forEach { if (it.y > level.height + 3 && it.state != EnemyState.Gone) setEnemyState(it, EnemyState.Gone) }
        while (effects.isNotEmpty() && time - effects.first().startedAt > T.EFFECT_TIME) effects.removeFirst()
        updatePose(dt)
    }

    private fun updatePlayer(input: PlatformerInput, pressedJump: Boolean, pressedAttack: Boolean, dt: Float) {
        val p = player
        p.attackTimer = max(0f, p.attackTimer - dt)
        p.invulnerable = max(0f, p.invulnerable - dt)
        val hurt = p.hurtTimer > 0f
        p.hurtTimer = max(0f, p.hurtTimer - dt)
        val dir = if (hurt) 0 else (if (input.right) 1 else 0) - (if (input.left) 1 else 0)
        if (dir != 0) p.facingRight = dir > 0

        // Correr: acelera hacia la velocidad pedida.
        val target = dir * T.RUN_SPEED
        val accel = when {
            hurt -> 0f
            dir == 0 && p.onGround -> T.GROUND_DECEL
            p.onGround -> T.GROUND_ACCEL
            else -> T.AIR_ACCEL
        }
        p.vx = approach(p.vx, target, accel * dt)

        // Saltar: con un margen después de dejar el borde y un margen si se apretó un poco antes.
        p.coyote = if (p.onGround) T.COYOTE else max(0f, p.coyote - dt)
        p.jumpBuffer = if (pressedJump) T.JUMP_BUFFER else max(0f, p.jumpBuffer - dt)
        if (!hurt && p.jumpBuffer > 0f && p.coyote > 0f) {
            p.vy = -T.JUMP_SPEED
            addEffect(EffectKind.Jump, p.centerX, p.bottom)
            p.jumpBuffer = 0f
            p.coyote = 0f
            p.onGround = false
        }
        // Soltar el botón antes corta el salto: saltitos cortos.
        if (p.jumpHeld && !input.jump && p.vy < 0f) p.vy *= T.JUMP_CUT
        p.jumpHeld = input.jump

        if (pressedAttack && p.attackTimer == 0f && !hurt) {
            p.attackTimer = T.ATTACK_TIME
            p.hitThisAttack.clear()
        }

        moveHorizontally(p, dir, dt)
        val wasOnGround = p.onGround
        val fallSpeed = p.vy
        fall(p, dt)
        if (!wasOnGround && p.onGround && fallSpeed > T.LAND_DUST_SPEED) addEffect(EffectKind.Land, p.centerX, p.bottom)
        if (abs(p.vx) < 0.2f && dir == 0 && p.onGround && p.attackTimer == 0f) p.idleTime += dt else p.idleTime = 0f
        if (p.attackTimer > 0f) attackHits()
    }

    /** Camina y, si hay una caja o una Pelusa aturdida adelante y está en el piso, la empuja (más despacio). */
    private fun moveHorizontally(p: PlayerBody, dir: Int, dt: Float) {
        p.pushing = false
        val pushed = if (dir != 0 && p.onGround) pushableAhead(p, dir) else null
        if (pushed != null) {
            val speed = if (pushed is EnemyBody) T.PUSH_ENEMY_SPEED else T.PUSH_SPEED
            p.vx = dir * min(abs(p.vx), speed)
            val before = pushed.x
            collider.moveX(pushed, p.vx * dt)
            p.pushing = pushed.x != before
        }
        collider.moveX(p, p.vx * dt)
    }

    private fun pushableAhead(p: PlayerBody, dir: Int): Body? {
        val candidates = crates + enemies.filter { it.state == EnemyState.Stunned && it.solidToPlayer && it.onGround }
        return candidates.firstOrNull { c ->
            val touching = if (dir > 0) abs(c.x - p.right) < 0.05f else abs(c.right - p.x) < 0.05f
            touching && p.bottom > c.y + 0.1f && p.y < c.bottom - 0.1f
        }
    }

    private fun fall(body: Body, dt: Float) {
        body.vy = min(body.vy + T.GRAVITY * dt, T.MAX_FALL)
        collider.moveY(body, body.vy * dt)
    }

    private fun attackHits() {
        val p = player
        val elapsed = T.ATTACK_TIME - p.attackTimer
        if (elapsed < T.ATTACK_FROM || elapsed > T.ATTACK_TO) return
        val hx = if (p.facingRight) p.centerX else p.centerX - T.ATTACK_REACH - p.w / 2
        val hw = T.ATTACK_REACH + p.w / 2
        val hy = p.y + p.h * 0.15f
        val hh = p.h * 0.75f
        // Un golpe rompe una sola frágil: la más cercana a la altura del golpe. Si no, al golpear
        // subiendo o bajando se rompían dos de una torre y no se podía elegir cuál.
        if (p.hitThisAttack.none { it is FragileBody }) {
            val middle = hy + hh / 2
            fragile.filter { it.solid && it.overlaps(hx, hy, hw, hh) }
                .minByOrNull { abs(it.y + it.h / 2 - middle) }
                ?.let { box ->
                    box.breakTime = 0f
                    p.hitThisAttack += box
                    addEffect(EffectKind.Hit, box.centerX, box.y + box.h / 2)
                }
        }
        for (enemy in enemies) {
            if (enemy in p.hitThisAttack || !enemy.overlaps(hx, hy, hw, hh)) continue
            p.hitThisAttack += enemy
            if (enemy.state == EnemyState.Walking || enemy.state == EnemyState.Stunned) {
                addEffect(EffectKind.Hit, enemy.centerX, enemy.y + enemy.h / 2)
            }
            hitEnemy(enemy)
        }
    }

    /** Un golpe aturde; otro golpe con la Pelusa aturdida la hace desaparecer. */
    private fun hitEnemy(enemy: EnemyBody) {
        when (enemy.state) {
            EnemyState.Walking -> setEnemyState(enemy, EnemyState.Stunned)
            EnemyState.Stunned -> setEnemyState(enemy, EnemyState.Vanishing)
            else -> Unit
        }
    }

    private fun setEnemyState(enemy: EnemyBody, state: EnemyState) {
        enemy.state = state
        enemy.stateTime = 0f
        enemy.vx = 0f
        if (state == EnemyState.Stunned) enemy.solidToPlayer = !player.overlaps(enemy)
    }

    private fun standingOn(e: EnemyBody) =
        player.onGround && abs(player.bottom - e.y) < 0.06f && player.right > e.x + 0.05f && player.x < e.right - 0.05f

    private fun updateEnemy(e: EnemyBody, dt: Float) {
        e.stateTime += dt
        when (e.state) {
            EnemyState.Gone -> {
                val far = abs(player.centerX - (e.startX + e.w / 2)) > T.ENEMY_RESPAWN_DISTANCE
                if (e.stateTime >= T.ENEMY_RESPAWN && far) respawnEnemy(e)
                return
            }
            EnemyState.Vanishing -> if (e.stateTime >= T.VANISH_TIME) setEnemyState(e, EnemyState.Gone)
            EnemyState.Stunned -> {
                if (!e.solidToPlayer && !player.overlaps(e)) e.solidToPlayer = true
                if (e.stateTime >= T.STUN_TIME && !standingOn(e)) setEnemyState(e, EnemyState.Walking)
            }
            EnemyState.Walking -> {
                val dir = if (e.facingRight) 1f else -1f
                // Da la vuelta contra una pared o antes de caerse de un borde.
                val frontX = if (e.facingRight) e.right + 0.05f else e.x - 0.05f
                val ledge = e.onGround && !collider.supportAt(frontX, e.bottom + 0.1f)
                val hit = collider.moveX(e, dir * T.ENEMY_SPEED * dt)
                if (hit != null || ledge) e.facingRight = !e.facingRight
            }
        }
        if (e.state != EnemyState.Gone) fall(e, dt)
    }

    private fun respawnEnemy(e: EnemyBody) {
        e.x = e.startX
        e.y = e.startY
        e.vy = 0f
        e.facingRight = false
        setEnemyState(e, EnemyState.Walking)
    }

    private fun updateSwitches(dt: Float) {
        val standing = buildList<Body> {
            add(player)
            addAll(crates)
            addAll(enemies.filter { it.state != EnemyState.Gone && it.state != EnemyState.Vanishing })
        }
        for (button in buttons) {
            val left = button.cell.x + 0.1f
            val right = button.cell.x + 0.9f
            val floor = button.cell.y + 1f
            button.pressed = standing.any { b ->
                b.onGround && abs(b.bottom - floor) < 0.06f && min(b.right, right) - max(b.x, left) > 0.15f
            }
        }
        for (door in doors) {
            val open = buttons.any { it.pressed && it.color == door.color }
            // No se cierra encima de alguien.
            val blocked = !open && door.openness > 0f && standing.any { it.overlaps(door.x, door.top, 1f, 3f) }
            door.openness = when {
                open -> min(1f, door.openness + T.DOOR_SPEED * dt)
                blocked -> door.openness
                else -> max(0f, door.openness - T.DOOR_SPEED * dt)
            }
        }
    }

    private fun touchThings() {
        val p = player
        for (cp in checkpoints) {
            if (!cp.active && p.overlaps(cp.cell.x.toFloat(), cp.cell.y - 1f, 1f, 2f)) {
                checkpoints.forEach { it.active = false }
                cp.active = true
                respawn = cp.cell
                addEffect(EffectKind.Sparkle, cp.cell.x + 0.5f, cp.cell.y - 0.6f)
            }
        }
        for (coin in coins) {
            if (coin.collectedAt == null && p.overlaps(coin.cell.x + COIN_INSET, coin.cell.y + COIN_INSET, COIN_SIZE, COIN_SIZE)) {
                coin.collectedAt = time
                addEffect(EffectKind.Sparkle, coin.cell.x + 0.5f, coin.cell.y + 0.5f)
            }
        }
        if (p.overlaps(level.goal.x.toFloat(), level.goal.y - 1f, 2f, 2f)) {
            wonTime = 0f
            p.vx = 0f
            return
        }
        for (e in enemies) {
            if (e.state != EnemyState.Walking || !p.overlaps(e)) continue
            if (p.vy > 0f && p.bottom - e.y < 0.4f) {
                setEnemyState(e, EnemyState.Stunned)
                p.vy = -T.STOMP_BOUNCE
            } else if (p.invulnerable == 0f) {
                hurt(fromRight = e.centerX > p.centerX)
            }
        }
    }

    private fun hurt(fromRight: Boolean) {
        val p = player
        hearts -= 1
        if (hearts <= 0) {
            respawnPlayer(refill = true)
            return
        }
        p.hurtTimer = T.HURT_TIME
        p.invulnerable = T.INVULNERABLE
        p.vx = if (fromRight) -T.KNOCKBACK_X else T.KNOCKBACK_X
        p.vy = -T.KNOCKBACK_Y
        p.attackTimer = 0f
    }

    private fun fellOut() {
        hearts -= 1
        respawnPlayer(refill = hearts <= 0)
    }

    private fun respawnPlayer(refill: Boolean) {
        if (refill) hearts = T.HEARTS
        placePlayer(respawn)
        player.hurtTimer = 0f
        player.attackTimer = 0f
        player.invulnerable = T.INVULNERABLE
    }

    /** Una caja que se cayó del nivel vuelve a su lugar, así el nivel nunca queda imposible. */
    private fun resetCrate(crate: CrateBody) {
        crate.x = crate.startX
        crate.y = crate.startY
        crate.vx = 0f
        crate.vy = 0f
    }

    private fun updatePose(dt: Float) {
        val p = player
        val pose = when {
            wonTime != null -> Pose.Win
            p.hurtTimer > 0f -> Pose.Hurt
            p.attackTimer > 0f -> Pose.Attack
            !p.onGround -> Pose.Jump
            p.pushing -> Pose.Push
            abs(p.vx) > 0.3f -> Pose.Walk
            p.idleTime > T.WAIT_AFTER -> Pose.Wait
            else -> Pose.Idle
        }
        if (pose != p.pose) {
            p.pose = pose
            p.poseTime = 0f
        } else {
            p.poseTime += dt
        }
    }

    fun snapshot() = PlatformerSnapshot(
        time = time,
        player = PlayerView(
            x = player.x, y = player.y, width = player.w, height = player.h,
            facingRight = player.facingRight, pose = player.pose, poseTime = player.poseTime,
            vy = player.vy, invulnerable = player.invulnerable > 0f,
        ),
        hearts = hearts,
        crates = crates.map { CrateView(it.x, it.y) },
        fragileCrates = fragile.filter { (it.breakTime ?: 0f) < T.BREAK_TIME }.map { FragileView(it.x, it.y, it.breakTime) },
        buttons = buttons.map { ButtonView(it.cell.x, it.cell.y, it.color, it.pressed) },
        doors = doors.map { DoorView(it.cell.x, it.cell.y, it.color, it.openness) },
        enemies = enemies.filter { it.state != EnemyState.Gone }.map {
            EnemyView(it.x, it.y, it.w, it.facingRight, it.state, it.stateTime)
        },
        checkpoints = checkpoints.map { CheckpointView(it.cell.x, it.cell.y, it.active) },
        coins = coins.map { CoinView(it.cell.x, it.cell.y, it.collectedAt) },
        effects = effects.toList(),
        wonTime = wonTime,
    )

    private fun addEffect(kind: EffectKind, x: Float, y: Float) {
        effects.addLast(EffectView(kind, x, y, time))
    }

    private companion object {
        /** La moneda se agarra al tocar su parte del medio, no las puntas de la celda. */
        const val COIN_INSET = 0.15f
        const val COIN_SIZE = 0.7f
    }

    private fun approach(value: Float, target: Float, delta: Float) = when {
        value < target -> min(value + delta, target)
        else -> max(value - delta, target)
    }
}
