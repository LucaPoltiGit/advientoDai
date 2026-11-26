package com.adviento.calendario.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Campanitas sintetizadas en el momento, sin archivos de audio.
 * Se reemplaza por sonidos definitivos cambiando solo esta clase.
 */
class GeneratedSoundEffects(
    private val scope: CoroutineScope,
    private val dispatcher: CoroutineDispatcher,
) : SoundEffects {

    private val cache = mutableMapOf<SoundEffect, ShortArray>()

    override fun play(effect: SoundEffect) {
        scope.launch(dispatcher) {
            val samples = synchronized(cache) { cache.getOrPut(effect) { render(effect) } }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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

    private fun render(effect: SoundEffect): ShortArray = when (effect) {
        SoundEffect.DoorOpened -> chime(listOf(Note(880.0, 0.0)), seconds = 0.6)
        SoundEffect.CodeRevealed -> chime(listOf(Note(659.3, 0.0), Note(987.8, 0.12)), seconds = 0.9)
        SoundEffect.GiftRevealed -> chime(
            listOf(Note(523.3, 0.0), Note(659.3, 0.12), Note(784.0, 0.24), Note(1046.5, 0.36)),
            seconds = 1.4,
        )
        SoundEffect.Zap -> zap()
        SoundEffect.Munch -> chime(listOf(Note(196.0, 0.0), Note(174.6, 0.14)), seconds = 0.4)
        SoundEffect.UiiaiMusic -> chime(UIIAI_MELODY.mapIndexed { i, f -> Note(f, i * NOTE_SECONDS) }, seconds = 6.0)
    }

    /** Chasquido eléctrico: ruido que se apaga rápido sobre un zumbido agudo. */
    private fun zap(): ShortArray {
        val total = (0.35 * SAMPLE_RATE).toInt()
        val random = kotlin.random.Random(ZAP_SEED)
        return ShortArray(total) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val value = exp(-t * 12) * (random.nextDouble(-1.0, 1.0) * 0.7 + 0.3 * sin(2 * PI * 1800 * t))
            (value * VOLUME * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private data class Note(val frequency: Double, val startSeconds: Double)

    /** Tono de campana: fundamental más un armónico inarmónico, con caída exponencial. */
    private fun chime(notes: List<Note>, seconds: Double): ShortArray {
        val total = (seconds * SAMPLE_RATE).toInt()
        val mix = DoubleArray(total)
        notes.forEach { note ->
            val start = (note.startSeconds * SAMPLE_RATE).toInt()
            for (i in start until total) {
                val t = (i - start).toDouble() / SAMPLE_RATE
                val envelope = exp(-t * DECAY) * minOf(1.0, t * ATTACK)
                mix[i] += envelope * (sin(2 * PI * note.frequency * t) + 0.3 * sin(2 * PI * note.frequency * 2.76 * t))
            }
        }
        val peak = mix.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1.0)
        return ShortArray(total) { (mix[it] / peak * VOLUME * Short.MAX_VALUE).toInt().toShort() }
    }

    private companion object {
        const val SAMPLE_RATE = 44_100
        const val DECAY = 5.0
        const val ATTACK = 400.0
        const val VOLUME = 0.5
        const val RELEASE_MARGIN_MILLIS = 100L
        const val ZAP_SEED = 11
        const val NOTE_SECONDS = 0.18

        /** Melodía propia y pegadiza para el gatito que gira; no copia ninguna canción. */
        val UIIAI_MELODY = listOf(
            523.3, 659.3, 784.0, 659.3, 880.0, 784.0, 659.3, 523.3,
            587.3, 698.5, 880.0, 698.5, 987.8, 880.0, 698.5, 587.3,
            523.3, 659.3, 784.0, 1046.5, 987.8, 880.0, 784.0, 659.3,
            698.5, 659.3, 587.3, 523.3, 587.3, 659.3, 784.0, 1046.5,
        )
    }
}
