package com.adviento.calendario.domain.platformer

/** Qué está haciendo el personaje; la pantalla elige la animación. */
enum class Pose { Idle, Walk, Jump, Attack, Hurt, Win, Push, Wait }

enum class EnemyState { Walking, Stunned, Vanishing, Gone }

data class PlayerView(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val facingRight: Boolean,
    val pose: Pose,
    /** Segundos desde que empezó esta pose. */
    val poseTime: Float,
    val vy: Float,
    /** Parpadea mientras no lo pueden lastimar. */
    val invulnerable: Boolean,
)

data class CrateView(val x: Float, val y: Float)

/** [breakTime] es `null` mientras está entera; si no, segundos desde el golpe. */
data class FragileView(val x: Float, val y: Float, val breakTime: Float?)

data class ButtonView(val x: Int, val y: Int, val color: SwitchColor, val pressed: Boolean)

/** [openness] de 0 (cerrada) a 1 (abierta). Ocupa de y-2 a y+1. */
data class DoorView(val x: Int, val y: Int, val color: SwitchColor, val openness: Float)

data class EnemyView(
    val x: Float,
    val y: Float,
    val size: Float,
    val facingRight: Boolean,
    val state: EnemyState,
    val stateTime: Float,
)

data class CheckpointView(val x: Int, val y: Int, val active: Boolean)

/** Efectos cortos: polvo al saltar y al caer, golpe, y brillo al agarrar una moneda o prender un farol. */
enum class EffectKind { Jump, Land, Hit, Sparkle }

/** Efecto en ([x], [y]) (abajo al medio para el polvo, el centro para los demás) desde [startedAt]. */
data class EffectView(val kind: EffectKind, val x: Float, val y: Float, val startedAt: Float)

/** Moneda en su celda; [collectedAt] es el momento del juego en que se agarró, o `null`. */
data class CoinView(val x: Int, val y: Int, val collectedAt: Float?)

/** Foto del mundo para dibujar un cuadro. */
data class PlatformerSnapshot(
    val time: Float,
    val player: PlayerView,
    val hearts: Int,
    val crates: List<CrateView>,
    val fragileCrates: List<FragileView>,
    val buttons: List<ButtonView>,
    val doors: List<DoorView>,
    val enemies: List<EnemyView>,
    val checkpoints: List<CheckpointView>,
    /** Todas las monedas, en el orden del nivel (moneda 1, 2 y 3). */
    val coins: List<CoinView>,
    val effects: List<EffectView>,
    /** Segundos desde que llegó a la meta, o `null` si todavía no. */
    val wonTime: Float?,
)

/** Cuántas monedas se agarraron en esta partida. */
val PlatformerSnapshot.coinsCollected: Int get() = coins.count { it.collectedAt != null }
