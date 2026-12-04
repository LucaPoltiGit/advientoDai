package com.adviento.calendario.sound

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Cómo suena cada efecto, sintetizado en el momento (sin archivos de audio).
 * Kotlin puro: se prueba sin Android y se reemplaza cambiando solo este archivo.
 */
internal object SoundRecipes {

    fun render(effect: SoundEffect): ShortArray = when (effect) {
        SoundEffect.DoorFlap -> doorFlap()
        SoundEffect.LockedKnock -> knock()
        SoundEffect.Boing -> boing()
        SoundEffect.SoundOn -> bells(listOf(784.0 to 0.0, 1174.7 to 0.09), seconds = 0.6, decay = 7.0, volume = 0.4)
        SoundEffect.DoorOpened -> SoundBuffer(1.0).apply {
            add(0.0, bell(880.0))
            add(0.08, bell(1318.5, amplitude = 0.7))
            sparkle(0.1, 0.35, count = 5, seed = 3)
        }.toPcm(0.5)
        SoundEffect.CodeRevealed -> SoundBuffer(1.8).apply {
            listOf(523.3, 659.3, 784.0, 1046.5).forEachIndexed { i, f -> add(i * 0.12, bell(f)) }
            add(0.48, bell(1568.0, decay = 3.0, amplitude = 0.5))
            sparkle(0.4, 0.9, count = 12, seed = 5)
        }.toPcm(0.55)
        SoundEffect.WrongCode -> wrongCode()
        SoundEffect.BoxOpened -> boxOpened()
        SoundEffect.RouletteTick -> rouletteTick()
        SoundEffect.RouletteWin -> rouletteWin()
        SoundEffect.VoucherPop1 -> voucherPop(523.3)
        SoundEffect.VoucherPop2 -> voucherPop(659.3)
        SoundEffect.VoucherPop3 -> voucherPop(784.0)
        SoundEffect.Stamp -> stamp()
        SoundEffect.Kiss -> kiss()
        SoundEffect.Zap -> zap()
        SoundEffect.Hoot -> hoot()
        SoundEffect.Buzz -> buzz()
        SoundEffect.Munch -> bells(listOf(196.0 to 0.0, 174.6 to 0.14), seconds = 0.4)
        SoundEffect.UiiaiMusic -> bells(UIIAI_MELODY.mapIndexed { i, f -> f to i * UIIAI_NOTE_SECONDS }, seconds = 6.0)
        // Acorde de do mayor repartido entre los cuatro botones del Simón.
        SoundEffect.Tone1 -> bells(listOf(523.3 to 0.0), seconds = 0.45)
        SoundEffect.Tone2 -> bells(listOf(659.3 to 0.0), seconds = 0.45)
        SoundEffect.Tone3 -> bells(listOf(784.0 to 0.0), seconds = 0.45)
        SoundEffect.Tone4 -> bells(listOf(1046.5 to 0.0), seconds = 0.45)
        SoundEffect.Match -> bells(listOf(784.0 to 0.0, 1174.7 to 0.08), seconds = 0.5)
        SoundEffect.Miss -> bells(listOf(311.1 to 0.0, 261.6 to 0.1), seconds = 0.45)
        SoundEffect.PianoC, SoundEffect.PianoCSharp, SoundEffect.PianoD, SoundEffect.PianoDSharp,
        SoundEffect.PianoE, SoundEffect.PianoF, SoundEffect.PianoFSharp, SoundEffect.PianoG,
        SoundEffect.PianoGSharp, SoundEffect.PianoA, SoundEffect.PianoASharp, SoundEffect.PianoB,
        SoundEffect.PianoHighC -> piano(SoundEffect.pianoKeys.indexOf(effect))
        SoundEffect.HintSolved -> SoundBuffer(1.3).apply {
            listOf(587.3, 784.0, 987.8, 1174.7).forEachIndexed { i, f -> add(i * 0.1, bell(f)) }
            sparkle(0.3, 0.5, count = 6, seed = 7)
        }.toPcm(0.5)
    }

    /** Nota de piano: [semitone] semitonos arriba del do central, con martillo suave y cola larga. */
    private fun piano(semitone: Int) = SoundBuffer(1.6).apply {
        val f = 261.63 * 2.0.pow(semitone / 12.0)
        add(0.0, tone(listOf(1.0, 0.55, 0.3, 0.18, 0.1, 0.05)) { f }.shaped { t -> envelope(t, 0.004, 2.6) * (0.75 + 0.25 * exp(-t * 9)) })
        // Un poquito desafinada contra sí misma, como dos cuerdas de la misma tecla.
        add(0.0, tone(listOf(0.5, 0.2)) { f * 1.0018 }.shaped { t -> envelope(t, 0.004, 3.2) })
        add(0.0, noise(semitone + 11, 1_500.0, 5_000.0).shaped { t -> 0.12 * envelope(t, 0.0005, 90.0) })
    }.toPcm(0.55)

    private fun bells(notes: List<Pair<Double, Double>>, seconds: Double, decay: Double = 5.0, volume: Double = 0.5) =
        SoundBuffer(seconds).apply { notes.forEach { (f, start) -> add(start, bell(f, decay)) } }.toPcm(volume)

    /** Papel que se levanta (soplido que sube) y la solapa que golpea suave contra el costado. */
    private fun doorFlap() = SoundBuffer(0.6).apply {
        val swish = 0.32
        add(
            0.0,
            noise(seed = 1, low = { t -> 500 + 2_400 * t / swish }, high = { t -> 1_400 + 6_000 * t / swish })
                .shaped { t -> sin(PI * t / swish).let { it * it } * 0.7 },
            length = swish,
        )
        add(0.3, tone { t -> 90 + 70 * exp(-t * 30) }.shaped { t -> envelope(t, 0.002, 28.0) })
        add(0.3, noise(seed = 2, low = 60.0, high = 1_200.0).shaped { t -> 0.5 * envelope(t, 0.001, 70.0) })
        add(0.33, bell(1568.0, decay = 9.0, amplitude = 0.18))
    }.toPcm(0.55)

    /** Toc, toc: dos golpecitos de madera sobre la cajita cerrada. */
    private fun knock() = SoundBuffer(0.45).apply {
        listOf(0.0 to 1.0, 0.15 to 0.8).forEachIndexed { i, (start, level) ->
            add(start, tone { t -> 170 + 70 * exp(-t * 25) }.shaped { t -> level * envelope(t, 0.001, 35.0) })
            add(start, tone { t -> 2.4 * (170 + 70 * exp(-t * 25)) }.shaped { t -> 0.4 * level * envelope(t, 0.001, 60.0) })
            add(start, noise(seed = 10 + i, low = 1_500.0, high = 5_000.0).shaped { t -> 0.5 * level * envelope(t, 0.0005, 300.0) })
        }
    }.toPcm(0.6)

    /** Resorte gracioso para la puerta impaciente. */
    private fun boing() = SoundBuffer(0.8).apply {
        add(
            0.0,
            tone(listOf(1.0, 0.35, 0.15)) { t ->
                140 + 260 * (1 - exp(-t * 14)) + 70 * exp(-t * 3) * sin(2 * PI * 9 * t)
            }.shaped { t -> envelope(t, 0.005, 3.2) },
        )
    }.toPcm(0.5)

    /** "Bop bop" descendente y suave: no es un error grave, solo hay que volver a probar. */
    private fun wrongCode() = SoundBuffer(0.5).apply {
        listOf(233.1 to 0.0, 174.6 to 0.16).forEach { (f, start) ->
            add(
                start,
                tone(listOf(1.0, 0.5, 0.3, 0.15)) { t -> f * (1 - 0.15 * t) }.shaped { t -> envelope(t, 0.01, 9.0) },
                length = 0.3,
            )
        }
    }.toPcm(0.4)

    /** Papel de regalo que se rompe a tirones y la tapa que salta. */
    private fun boxOpened() = SoundBuffer(0.75).apply {
        val random = Random(21)
        repeat(14) { i ->
            val level = random.nextDouble(0.4, 1.0)
            add(
                random.nextDouble(0.0, 0.32),
                noise(seed = 30 + i, low = 1_800.0, high = 6_500.0).shaped { t -> level * envelope(t, 0.001, 90.0) },
                length = 0.06,
            )
        }
        add(0.36, tone(listOf(1.0, 0.3)) { t -> 300 + 400 * exp(-t * 35) }.shaped { t -> envelope(t, 0.002, 30.0) })
        add(0.38, bell(1046.5, decay = 6.0, amplitude = 0.3))
        sparkle(0.4, 0.25, count = 4, seed = 22)
    }.toPcm(0.55)

    /** Clic seco de la lengüeta de la ruleta. */
    private fun rouletteTick() = SoundBuffer(0.06).apply {
        add(0.0, noise(seed = 40, low = 2_500.0, high = 7_000.0).shaped { t -> 0.6 * envelope(t, 0.0003, 400.0) })
        add(0.0, tone { 1_900.0 }.shaped { t -> 0.5 * envelope(t, 0.0003, 180.0) })
    }.toPcm(0.3)

    /** "¡Ta-da!": dos notas cortas de metal y el acorde final con destellos. */
    private fun rouletteWin() = SoundBuffer(1.5).apply {
        val brass = listOf(1.0, 0.6, 0.4, 0.25, 0.15)
        add(0.0, tone(brass) { 784.0 }.shaped { t -> envelope(t, 0.015, 12.0) }, length = 0.14)
        add(0.12, tone(brass) { 784.0 }.shaped { t -> envelope(t, 0.015, 12.0) }, length = 0.14)
        listOf(784.0, 1046.5, 1318.5).forEach { f ->
            add(0.26, tone(brass) { t -> f * (1 + 0.004 * sin(2 * PI * 5.5 * t)) }.shaped { t -> 0.7 * envelope(t, 0.02, 2.6) })
        }
        sparkle(0.3, 0.8, count = 8, seed = 50)
    }.toPcm(0.5)

    /** Burbujita que sube cuando aparece cada vale; cada uno un poco más agudo. */
    private fun voucherPop(base: Double) = SoundBuffer(0.35).apply {
        add(0.0, tone(listOf(1.0, 0.2)) { t -> base * (1 + 0.9 * (1 - exp(-t * 60))) }.shaped { t -> envelope(t, 0.002, 18.0) })
        add(0.03, bell(base * 2, decay = 12.0, amplitude = 0.25))
    }.toPcm(0.45)

    /** Sello de goma sobre el papel y un ding de "canjeado". */
    private fun stamp() = SoundBuffer(0.6).apply {
        add(0.0, tone { t -> 60 + 60 * exp(-t * 40) }.shaped { t -> envelope(t, 0.001, 22.0) })
        add(0.0, noise(seed = 60, low = 80.0, high = 900.0).shaped { t -> 0.6 * envelope(t, 0.001, 40.0) })
        add(0.0, noise(seed = 61, low = 2_000.0, high = 6_000.0).shaped { t -> 0.35 * envelope(t, 0.0005, 120.0) })
        add(0.14, bell(1318.5, decay = 7.0, amplitude = 0.25))
    }.toPcm(0.55)

    /** "¡Muac!" y corazoncitos que suben. */
    private fun kiss() = SoundBuffer(0.95).apply {
        add(0.0, noise(seed = 70, low = 1_500.0, high = 6_000.0).shaped { t -> 0.8 * envelope(t, 0.0005, 250.0) })
        add(0.0, tone(listOf(1.0, 0.25)) { t -> 500 + 900 * (1 - exp(-t * 40)) }.shaped { t -> 0.7 * envelope(t, 0.003, 30.0) })
        listOf(1318.5 to 0.18, 1760.0 to 0.28, 2093.0 to 0.38).forEach { (f, start) ->
            add(start, bell(f, decay = 6.0, amplitude = 0.35))
        }
    }.toPcm(0.5)

    /** "¡Uh-uh!" de búho enojado: dos ululatos graves con un gruñido que vibra. */
    private fun hoot() = SoundBuffer(0.9).apply {
        listOf(Triple(0.0, 420.0, 0.22), Triple(0.28, 360.0, 0.45)).forEach { (start, f, length) ->
            add(
                start,
                tone(listOf(1.0, 0.25, 0.1)) { t -> f * (1 - 0.12 * t / length) }
                    .shaped { t -> envelope(t, 0.04, 4.0) * (0.8 + 0.2 * sin(2 * PI * 32 * t)) },
                length = length,
            )
            add(start, noise(seed = 80, low = 200.0, high = 900.0).shaped { t -> 0.15 * envelope(t, 0.03, 8.0) }, length = length)
        }
    }.toPcm(0.5)

    /** Zumbido de mosca que se acerca y se aleja. */
    private fun buzz() = SoundBuffer(1.6).apply {
        add(
            0.0,
            tone(listOf(1.0, 0.8, 0.6, 0.45, 0.3, 0.2)) { t -> 200 + 25 * sin(2 * PI * 7 * t) + 30 * sin(PI * t / 1.6) }
                .shaped { t -> sin(PI * t / 1.6).let { it * it } },
        )
    }.toPcm(0.35)

    /** Chasquido eléctrico: ruido que se apaga rápido sobre un zumbido agudo. */
    private fun zap() = SoundBuffer(0.35).apply {
        val random = Random(11)
        add(0.0, { t -> exp(-t * 12) * (random.nextDouble(-1.0, 1.0) * 0.7 + 0.3 * sin(2 * PI * 1_800 * t)) })
    }.toPcm(0.5)

    private const val UIIAI_NOTE_SECONDS = 0.18

    /** Melodía propia y pegadiza para el gatito que gira; no copia ninguna canción. */
    private val UIIAI_MELODY = listOf(
        523.3, 659.3, 784.0, 659.3, 880.0, 784.0, 659.3, 523.3,
        587.3, 698.5, 880.0, 698.5, 987.8, 880.0, 698.5, 587.3,
        523.3, 659.3, 784.0, 1046.5, 987.8, 880.0, 784.0, 659.3,
        698.5, 659.3, 587.3, 523.3, 587.3, 659.3, 784.0, 1046.5,
    )
}
