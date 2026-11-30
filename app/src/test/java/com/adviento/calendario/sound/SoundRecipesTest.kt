package com.adviento.calendario.sound

import org.junit.Assert.assertTrue
import org.junit.Test

class SoundRecipesTest {

    @Test
    fun `todos los efectos suenan, duran poco y no saturan`() {
        SoundEffect.entries.forEach { effect ->
            val samples = SoundRecipes.render(effect)
            val seconds = samples.size.toDouble() / SAMPLE_RATE
            val peak = samples.maxOf { kotlin.math.abs(it.toInt()) }
            assertTrue("$effect dura $seconds s", seconds in 0.05..6.5)
            assertTrue("$effect está mudo", peak > Short.MAX_VALUE / 10)
            assertTrue("$effect satura", peak < Short.MAX_VALUE * 0.6)
        }
    }

    @Test
    fun `los efectos que se repiten seguido son cortitos`() {
        listOf(SoundEffect.RouletteTick, SoundEffect.LockedKnock).forEach { effect ->
            assertTrue("$effect", SoundRecipes.render(effect).size < SAMPLE_RATE / 2)
        }
    }
}
