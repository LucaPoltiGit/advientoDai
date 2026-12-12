package com.adviento.calendario.domain.platformer

/**
 * Los personajes que se pueden elegir. Todos saltan y corren igual; solo cambia el tamaño de su
 * cuerpo (en bloques), para que choquen donde se los ve.
 */
enum class PlatformerCharacter(val bodyWidth: Float, val bodyHeight: Float) {
    Dai(0.7f, 1.75f),
    Luca(0.7f, 1.8f),
    Pistacho(0.95f, 0.75f),
    Almendra(1.05f, 0.9f),
}

/** Lo que está apretado en los controles. */
data class PlatformerInput(
    val left: Boolean = false,
    val right: Boolean = false,
    val jump: Boolean = false,
    val attack: Boolean = false,
)

/** Números del movimiento, en bloques y segundos. */
object PlatformerTuning {
    const val STEP = 1f / 120f
    const val GRAVITY = 42f
    const val MAX_FALL = 18f
    const val RUN_SPEED = 6.5f
    const val PUSH_SPEED = 2.8f
    const val GROUND_ACCEL = 60f
    const val AIR_ACCEL = 38f
    const val GROUND_DECEL = 70f

    /** Llega a 2,86 bloques: sube 2 pero no 3. */
    const val JUMP_SPEED = 15.5f
    const val JUMP_CUT = 0.45f
    const val COYOTE = 0.1f
    const val JUMP_BUFFER = 0.12f
    const val STOMP_BOUNCE = 10f

    const val ATTACK_TIME = 0.42f
    const val ATTACK_FROM = 0.1f
    const val ATTACK_TO = 0.3f
    const val ATTACK_REACH = 0.9f

    const val HEARTS = 3
    const val HURT_TIME = 0.45f
    const val INVULNERABLE = 1.4f
    const val KNOCKBACK_X = 6f
    const val KNOCKBACK_Y = 7f

    const val ENEMY_SPEED = 1.5f
    const val ENEMY_SIZE = 0.8f
    /** Aturdida; si el personaje está parado encima, espera a que se baje. */
    const val STUN_TIME = 5f
    const val PUSH_ENEMY_SPEED = 2.2f
    const val VANISH_TIME = 0.6f
    const val BREAK_TIME = 0.45f

    /** Una Pelusa que desapareció vuelve a su lugar después de un rato (hay niveles que la necesitan). */
    const val ENEMY_RESPAWN = 10f

    /** No vuelve si el personaje está a menos de estos bloques de su lugar. */
    const val ENEMY_RESPAWN_DISTANCE = 4f

    const val EFFECT_TIME = 0.45f

    /** Velocidad de caída desde la que se levanta polvo al tocar el piso. */
    const val LAND_DUST_SPEED = 9f

    const val DOOR_SPEED = 3f
    const val WAIT_AFTER = 6f
}
