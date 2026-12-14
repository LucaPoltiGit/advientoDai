package com.adviento.calendario.domain.platformer

import com.adviento.calendario.domain.game16.GameSound

/**
 * Qué sonidos tocan entre dos cuadros del juego: se comparan las fotos del mundo, así el motor no
 * necesita saber nada de sonidos.
 */
object PlatformerSoundCues {

    fun between(previous: PlatformerSnapshot, next: PlatformerSnapshot): List<GameSound> {
        val cues = ArrayList<GameSound>()
        for (effect in next.effects) {
            if (effect.startedAt <= previous.time) continue
            when (effect.kind) {
                EffectKind.Jump -> cues += GameSound.Jump
                EffectKind.Land -> cues += GameSound.Land
                EffectKind.Hit -> cues += GameSound.Hit
                // El brillo acompaña a la moneda y al farol, que tienen su propio sonido.
                EffectKind.Sparkle -> Unit
            }
        }
        val before = previous.player.pose
        val now = next.player.pose
        if (now == Pose.Attack && before != Pose.Attack) cues += GameSound.Swing
        if (now == Pose.Push && before != Pose.Push) cues += GameSound.PushStart

        if (next.coinsCollected > previous.coinsCollected) cues += GameSound.Coin
        if (next.checkpoints.count { it.active } > previous.checkpoints.count { it.active }) cues += GameSound.Checkpoint
        if (next.fragileCrates.count { it.breakTime != null } > previous.fragileCrates.count { it.breakTime != null }) {
            cues += GameSound.FragileBreak
        }
        if (next.buttons.count { it.pressed } > previous.buttons.count { it.pressed }) cues += GameSound.ButtonPress
        for ((old, new) in previous.doors.zip(next.doors)) {
            if (old.openness == 0f && new.openness > 0f) cues += GameSound.DoorOpen
            if (old.openness == 1f && new.openness < 1f) cues += GameSound.DoorClose
        }
        for ((old, new) in previous.enemies.zip(next.enemies)) {
            if (old.state == new.state) continue
            if (new.state == EnemyState.Stunned) cues += GameSound.EnemyStunned
            if (new.state == EnemyState.Vanishing) cues += GameSound.EnemyGone
        }
        if (next.hearts < previous.hearts) cues += GameSound.Hurt
        if (next.hearts > previous.hearts) cues += GameSound.LostAllHearts
        if (previous.wonTime == null && next.wonTime != null) cues += GameSound.LevelWon
        return cues.distinct()
    }
}
