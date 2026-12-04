package com.adviento.calendario.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Reproduce los efectos de [SoundRecipes], sintetizados una vez y guardados en memoria. */
class GeneratedSoundEffects(
    private val scope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher,
) : SoundEffects {

    private val cache = mutableMapOf<SoundEffect, ShortArray>()

    init {
        // Se preparan todos de entrada para que el primero que suene no llegue tarde.
        scope.launch(dispatcher) { SoundEffect.entries.forEach(::samples) }
    }

    private fun samples(effect: SoundEffect) =
        synchronized(cache) { cache.getOrPut(effect) { SoundRecipes.render(effect) } }

    override fun play(effect: SoundEffect) {
        scope.launch(dispatcher) {
            val samples = samples(effect)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        // Mismo canal que los audios de los easter eggs: suena con el volumen multimedia
                        // aunque el celular esté en vibrar (los "sonidos del sistema" ahí se callan).
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(samples.size * 2)
                .build()
            try {
                track.write(samples, 0, samples.size)
                track.play()
                delay(samples.size * 1000L / SAMPLE_RATE + RELEASE_MARGIN_MILLIS)
            } finally {
                track.release()
            }
        }
    }

    private companion object {
        const val RELEASE_MARGIN_MILLIS = 100L
    }
}
