package com.adviento.calendario.domain.platformer

import com.adviento.calendario.domain.game16.GameSound
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformerSoundCuesTest {

    /** Juega [seconds] con [input] y junta los sonidos de cada cuadro. */
    private fun PlatformerWorld.cues(seconds: Float, input: PlatformerInput): List<GameSound> {
        val cues = ArrayList<GameSound>()
        var previous = snapshot()
        var left = seconds
        while (left > 0f) {
            update(1f / 60f, input)
            val next = snapshot()
            cues += PlatformerSoundCues.between(previous, next)
            previous = next
            left -= 1f / 60f
        }
        return cues
    }

    @Test
    fun `saltar, caer, agarrar la moneda y llegar a la meta suenan`() {
        val world = PlatformerWorld(
            PlatformerLevel.parse(
                listOf(
                    "..............",
                    "..............",
                    ".P....o.....G.",
                    "##############",
                ),
            ),
            PlatformerCharacter.Dai,
        )
        world.cues(0.5f, PlatformerInput())
        val jump = world.cues(0.1f, PlatformerInput(jump = true)) + world.cues(1.2f, PlatformerInput())
        assertTrue(jump.toString(), GameSound.Jump in jump)
        assertTrue(jump.toString(), GameSound.Land in jump)
        val rest = world.cues(4f, PlatformerInput(right = true))
        assertTrue(rest.toString(), GameSound.Coin in rest)
        assertTrue(rest.toString(), GameSound.LevelWon in rest)
    }

    @Test
    fun `golpear suena aunque no pegue en nada`() {
        val world = PlatformerWorld(PlatformerLevel.parse(listOf("......", ".P...G", "######")), PlatformerCharacter.Dai)
        world.cues(0.3f, PlatformerInput())
        val cues = world.cues(0.2f, PlatformerInput(attack = true))
        assertTrue(cues.toString(), GameSound.Swing in cues)
    }
}
