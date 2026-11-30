package com.adviento.calendario.sound

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

internal const val SAMPLE_RATE = 44_100
private const val TWO_PI = 2 * PI
private const val FADE_OUT_SECONDS = 0.01

/** Una voz: recibe el tiempo local en segundos, muestra por muestra y en orden. */
internal typealias Voice = (Double) -> Double

/** Pista mono donde se mezclan las partes de un efecto antes de pasarlo a PCM. */
internal class SoundBuffer(seconds: Double) {
    val samples = DoubleArray((seconds * SAMPLE_RATE).toInt())

    /** Suma [voice] desde [start] hasta el final de la pista (o durante [length] segundos). */
    fun add(start: Double, voice: Voice, length: Double = Double.MAX_VALUE) {
        val from = (start * SAMPLE_RATE).toInt()
        val to = if (length == Double.MAX_VALUE) samples.size else min(samples.size, from + (length * SAMPLE_RATE).toInt())
        for (i in from until to) samples[i] += voice((i - from).toDouble() / SAMPLE_RATE)
    }

    /** Normaliza al [volume] pedido y apaga los últimos milisegundos para que no chasquee. */
    fun toPcm(volume: Double): ShortArray {
        val peak = samples.maxOfOrNull { abs(it) }?.takeIf { it > 0.0 } ?: 1.0
        val fade = (FADE_OUT_SECONDS * SAMPLE_RATE).toInt()
        return ShortArray(samples.size) { i ->
            val tail = min(1.0, (samples.size - i).toDouble() / fade)
            (samples[i] / peak * volume * tail * Short.MAX_VALUE).toInt().toShort()
        }
    }
}

/** Sube en [attack] segundos y cae exponencialmente con [decay]. */
internal fun envelope(t: Double, attack: Double, decay: Double) = min(1.0, t / attack) * exp(-t * decay)

/** Campanita: fundamental con dos parciales inarmónicos que le dan el brillo metálico. */
internal fun bell(frequency: Double, decay: Double = 5.0, amplitude: Double = 1.0): Voice = { t ->
    amplitude * envelope(t, 0.0025, decay) * (
        sin(TWO_PI * frequency * t) + 0.3 * sin(TWO_PI * frequency * 2.76 * t) + 0.1 * sin(TWO_PI * frequency * 5.4 * t)
        )
}

/**
 * Tono cuya altura puede cambiar en el tiempo ([frequency]), con los armónicos [harmonics]
 * (amplitud de la fundamental, del segundo, del tercero...). Acumula la fase para no cortar.
 */
internal fun tone(harmonics: List<Double> = listOf(1.0), frequency: (Double) -> Double): Voice {
    var phase = 0.0
    return { t ->
        var value = 0.0
        harmonics.forEachIndexed { k, amplitude -> value += amplitude * sin(phase * (k + 1)) }
        phase = (phase + TWO_PI * frequency(t) / SAMPLE_RATE) % (TWO_PI * 1_000)
        value
    }
}

/** Ruido blanco filtrado entre [low] y [high] Hz (pueden cambiar en el tiempo). */
internal fun noise(seed: Int, low: (Double) -> Double, high: (Double) -> Double): Voice {
    val random = Random(seed)
    var lowPassed = 0.0
    var bandTop = 0.0
    return { t ->
        val x = random.nextDouble(-1.0, 1.0)
        bandTop += coefficient(high(t)) * (x - bandTop)
        lowPassed += coefficient(low(t)) * (x - lowPassed)
        bandTop - lowPassed
    }
}

internal fun noise(seed: Int, low: Double, high: Double): Voice = noise(seed, { low }, { high })

private fun coefficient(cutoff: Double) = 1 - exp(-TWO_PI * cutoff / SAMPLE_RATE)

/** Multiplica una voz por una envolvente. */
internal fun Voice.shaped(shape: (Double) -> Double): Voice = { t -> this(t) * shape(t) }

/** Destellos: [count] campanitas agudas al azar entre [start] y [start] + [span]. */
internal fun SoundBuffer.sparkle(start: Double, span: Double, count: Int, seed: Int, amplitude: Double = 0.22) {
    val random = Random(seed)
    repeat(count) {
        val frequency = random.nextDouble(2_000.0, 4_200.0)
        add(start + random.nextDouble(0.0, span), bell(frequency, decay = 14.0, amplitude = amplitude))
    }
}
