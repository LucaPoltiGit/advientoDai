package com.adviento.calendario.sound

enum class SoundEffect { DoorOpened, CodeRevealed, GiftRevealed, Zap, Munch, UiiaiMusic }

/** Reproduce efectos cortos; quien llama decide si el sonido está habilitado. */
fun interface SoundEffects {
    fun play(effect: SoundEffect)
}
