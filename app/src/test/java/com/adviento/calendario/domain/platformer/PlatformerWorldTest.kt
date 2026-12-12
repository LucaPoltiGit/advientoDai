package com.adviento.calendario.domain.platformer

import com.adviento.calendario.domain.platformer.levels.TestLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformerWorldTest {

    private fun world(vararg rows: String, character: PlatformerCharacter = PlatformerCharacter.Dai) =
        PlatformerWorld(PlatformerLevel.parse(rows.toList()), character)

    private fun PlatformerWorld.run(seconds: Float, input: PlatformerInput = PlatformerInput()) {
        var left = seconds
        while (left > 0f) {
            update(1f / 60f, input)
            left -= 1f / 60f
        }
    }

    private fun PlatformerWorld.jumpRight(seconds: Float) {
        run(0.05f, PlatformerInput(right = true))
        run(seconds, PlatformerInput(right = true, jump = true))
    }

    private val right = PlatformerInput(right = true)

    @Test
    fun `el personaje apoya en el piso`() {
        val w = world(
            "..........",
            "..........",
            ".P.......G",
            "##########",
        )
        w.run(1f)
        val p = w.snapshot().player
        assertEquals(3f, p.y + p.height, 0.01f)
        assertEquals(Pose.Idle, p.pose)
    }

    @Test
    fun `sube a dos bloques de alto pero no a tres`() {
        for (character in PlatformerCharacter.entries) {
            val two = world(
                "....G",
                ".....",
                "...##",
                "P..##",
                "#####",
                character = character,
            )
            two.jumpRight(1.2f)
            assertTrue("$character sube 2", two.snapshot().player.let { it.y + it.height } <= 2.01f)

            val three = world(
                "....G",
                "...##",
                "...##",
                "P..##",
                "#####",
                character = character,
            )
            three.jumpRight(1.2f)
            assertEquals("$character no sube 3", 4f, three.snapshot().player.let { it.y + it.height }, 0.01f)
        }
    }

    @Test
    fun `empuja la caja y la caja frena contra la pared`() {
        val w = world(
            "..........",
            "..........",
            "P.C......G",
            "##########",
        )
        w.run(4f, right)
        val crate = w.snapshot().crates.single()
        assertEquals(9f, crate.x, 0.01f)
    }

    @Test
    fun `la caja en el boton abre la puerta y bajarse la cierra`() {
        val w = world(
            "............",
            "............",
            "............",
            "P.C.rB.R...G",
            "############",
        )
        w.run(1.2f, right)
        assertTrue(w.snapshot().buttons.single().pressed)
        w.run(0.5f)
        assertEquals(1f, w.snapshot().doors.single().openness, 0.01f)
    }

    @Test
    fun `parado en el boton se abre y al irse se cierra`() {
        val w = world(
            "..........",
            "..........",
            "..........",
            "P.r.....RG",
            "##########",
        )
        w.run(0.3f, right)
        w.run(0.6f)
        assertTrue(w.snapshot().buttons.single().pressed)
        w.run(0.6f, PlatformerInput(left = true))
        w.run(0.6f)
        assertFalse(w.snapshot().buttons.single().pressed)
        assertEquals(0f, w.snapshot().doors.single().openness, 0.01f)
    }

    @Test
    fun `el golpe rompe la caja fragil`() {
        val w = world(
            "..........",
            "..........",
            "PF.......G",
            "##########",
        )
        w.run(0.5f)
        w.run(0.6f, PlatformerInput(attack = true))
        assertTrue(w.snapshot().fragileCrates.isEmpty())
    }

    @Test
    fun `caer en un pozo cuesta un corazon y vuelve al inicio`() {
        val w = world(
            "..........",
            "..........",
            "P........G",
            "###...####",
        )
        w.run(1.2f, right)
        w.run(1f)
        val s = w.snapshot()
        assertEquals(PlatformerTuning.HEARTS - 1, s.hearts)
        assertTrue(s.player.x < 3f)
        assertEquals(3f, s.player.y + s.player.height, 0.01f)
    }

    @Test
    fun `tocar la pelusa lastima y saltarle encima la aturde`() {
        val hurt = world(
            "..........",
            "..........",
            "P..E.....G",
            "##########",
        )
        hurt.run(1.5f, right)
        assertEquals(PlatformerTuning.HEARTS - 1, hurt.snapshot().hearts)

        val stomp = world(
            "..........",
            "..........",
            ".....B....",
            ".P.E.B...G",
            "##########",
        )
        stomp.run(0.2f)
        // La Pelusa camina hacia el personaje; él salta en el lugar y le cae encima.
        stomp.run(0.6f, PlatformerInput(jump = true))
        stomp.run(1f)
        val states = stomp.snapshot().enemies.map { it.state }
        assertEquals(PlatformerTuning.HEARTS, stomp.snapshot().hearts)
        assertEquals(listOf(EnemyState.Stunned), states)
    }

    @Test
    fun `llegar a la meta gana`() {
        val w = world(
            "......",
            "......",
            "P..G..",
            "######",
        )
        w.run(2f, right)
        assertNotNull(w.snapshot().wonTime)
        assertEquals(Pose.Win, w.snapshot().player.pose)
    }

    @Test
    fun `pasar por una moneda la agarra y quedan en orden de izquierda a derecha`() {
        val w = world(
            "..........",
            "........o.",
            ".P..o....G",
            "##########",
        )
        assertEquals(listOf(4, 8), w.snapshot().coins.map { it.x })
        w.run(0.8f, right)
        val s = w.snapshot()
        assertNotNull(s.coins[0].collectedAt)
        assertEquals(null, s.coins[1].collectedAt)
        assertEquals(1, s.coinsCollected)
    }

    @Test
    fun `la pelusa que desaparece vuelve a su lugar si el personaje esta lejos`() {
        val w = world(
            "....................",
            "....................",
            ".PE................G",
            "####################",
        )
        // Dos golpes: la primera vez la aturde, la segunda la hace desaparecer.
        w.run(0.3f, PlatformerInput(attack = true))
        w.run(0.3f)
        w.run(0.3f, PlatformerInput(attack = true))
        w.run(1f)
        assertTrue(w.snapshot().enemies.isEmpty())
        // Cerca de su lugar no vuelve; lejos, sí.
        w.run(PlatformerTuning.ENEMY_RESPAWN + 1f)
        assertTrue(w.snapshot().enemies.isEmpty())
        w.run(2.5f, right)
        w.run(1f)
        assertEquals(listOf(EnemyState.Walking), w.snapshot().enemies.map { it.state })
    }

    @Test
    fun `romper la fragil deja caer la caja sobre el boton y abre la puerta`() {
        val w = world(
            ".........",
            "...C.....",
            "...F.....",
            "..Pa..A.G",
            "#########",
        )
        w.run(0.3f, PlatformerInput(attack = true))
        w.run(1.5f)
        val s = w.snapshot()
        assertEquals(3f, s.crates.single().y, 0.01f)
        assertTrue(s.buttons.single().pressed)
        assertEquals(1f, s.doors.single().openness, 0.01f)
    }

    @Test
    fun `la caja empujada desde la repisa queda arriba de la otra`() {
        val w = world(
            "..........",
            ".PC.B.....",
            "###CB...G.",
            "##########",
        )
        w.run(1.5f, right)
        val crates = w.snapshot().crates.sortedBy { it.y }
        assertEquals(3f, crates[0].x, 0.05f)
        assertEquals(1f, crates[0].y, 0.01f)
        assertEquals(3f, crates[1].x, 0.05f)
        assertEquals(2f, crates[1].y, 0.01f)
    }

    @Test
    fun `la pelusa aturdida arriba del boton lo mantiene apretado`() {
        val base = PlatformerLevel.parse(
            listOf(
                "...........",
                "...........",
                "..PE....Y.G",
                "###########",
            ),
        )
        val tiles = (0 until base.height).flatMap { y -> (0 until base.width).map { x -> base.tile(x, y) } }
        val level = PlatformerLevel(
            width = base.width, height = base.height, tiles = tiles, start = base.start,
            crates = base.crates, fragileCrates = base.fragileCrates,
            buttons = listOf(ColoredCell(base.enemies.single(), SwitchColor.Yellow)),
            doors = base.doors, enemies = base.enemies, goal = base.goal, checkpoints = base.checkpoints,
            coins = base.coins, decorations = base.decorations,
        )
        val w = PlatformerWorld(level, PlatformerCharacter.Dai)
        w.run(0.3f, PlatformerInput(attack = true))
        w.run(1f)
        val s = w.snapshot()
        assertEquals(listOf(EnemyState.Stunned), s.enemies.map { it.state })
        assertTrue(s.buttons.single().pressed)
        assertEquals(1f, s.doors.single().openness, 0.01f)
    }

    /** Mundo con la Pelusa ya aturdida al lado del personaje (golpe al empezar). */
    private fun stunnedNextTo(vararg rows: String): PlatformerWorld {
        val w = world(*rows)
        w.run(0.3f, PlatformerInput(attack = true))
        w.run(0.2f)
        assertEquals(listOf(EnemyState.Stunned), w.snapshot().enemies.map { it.state })
        return w
    }

    @Test
    fun `la pelusa aturdida se empuja y cae al pozo`() {
        val w = stunnedNextTo(
            "............",
            "............",
            "..PE.......G",
            "######..####",
        )
        w.run(2f, right)
        // Cayó al pozo sin fondo: desaparece (y vuelve a su lugar más tarde).
        assertTrue("cayó en el pozo", w.snapshot().enemies.none { it.y < 3f })
    }

    @Test
    fun `parado arriba de la pelusa aturdida no se despierta`() {
        val w = stunnedNextTo(
            "............",
            "............",
            "..PE.......G",
            "############",
        )
        // Salta y, en el aire, se corre hasta quedar encima.
        w.run(0.2f, PlatformerInput(jump = true))
        repeat(60) {
            val s = w.snapshot()
            val e = s.enemies.single()
            w.run(1f / 60f, PlatformerInput(jump = true, right = s.player.x < e.x - 0.05f))
        }
        w.run(0.5f)
        val p = w.snapshot().player
        val e = w.snapshot().enemies.single()
        assertEquals(e.y, p.y + p.height, 0.05f)
        w.run(PlatformerTuning.STUN_TIME + 1f)
        assertEquals(EnemyState.Stunned, w.snapshot().enemies.single().state)
        assertEquals(PlatformerTuning.HEARTS, w.snapshot().hearts)
    }

    @Test
    fun `la pelusa aturdida sirve de escalón para una pared de 3`() {
        val w = stunnedNextTo(
            "..............",
            "..............",
            "...........G..",
            "........######",
            "........######",
            "..PE....######",
            "##############",
        )
        // La empuja hasta la pared, se sube arriba de ella y de ahí salta a la pared.
        w.run(2.5f, right)
        assertEquals(8f, w.snapshot().enemies.single().let { it.x + it.size }, 0.05f)
        w.jumpRight(0.8f)
        w.jumpRight(0.8f)
        val p = w.snapshot().player
        assertEquals(3f, p.y + p.height, 0.05f)
        assertTrue(p.x >= 8f)
    }

    @Test
    fun `un golpe desde el piso rompe solo la frágil de abajo`() {
        val w = world(
            "...........",
            "...........",
            ".....F.....",
            ".....F.....",
            ".P...F....G",
            "###########",
        )
        w.run(1f, right)
        w.run(0.05f, PlatformerInput(attack = true))
        w.run(1f)
        assertEquals(listOf(2f, 3f), w.snapshot().fragileCrates.map { it.y })
    }

    @Test
    fun `torre de frágiles, romper solo la de arriba y saltar desde las otras`() {
        val w = world(
            ".............",
            ".....o.......",
            ".............",
            ".............",
            ".....F.......",
            ".....F.......",
            ".P...F.....G.",
            "#############",
        )
        w.run(1f, right)
        // Golpe arriba del todo del salto (sin soltarlo, que lo corta): solo alcanza la de arriba.
        w.run(0.2f, PlatformerInput(jump = true))
        w.run(0.05f, PlatformerInput(jump = true, attack = true))
        w.run(1f)
        assertEquals(2, w.snapshot().fragileCrates.count { it.breakTime == null })
        // Se sube a las dos que quedan y salta derecho.
        w.run(0.05f, right)
        w.run(0.25f, PlatformerInput(right = true, jump = true))
        w.run(0.6f)
        assertEquals(5f, w.snapshot().player.let { it.y + it.height }, 0.05f)
        w.run(0.6f, PlatformerInput(jump = true))
        assertEquals(1, w.snapshot().coinsCollected)
    }

    @Test
    fun `una pelusa empujada al corral deja la puerta abierta`() {
        val w = stunnedNextTo(
            ".................",
            ".................",
            ".................",
            "..PE......A....G.",
            "####aa###########",
            "#################",
        )
        repeat(240) {
            val e = w.snapshot().enemies.single()
            w.run(1f / 60f, PlatformerInput(right = e.y < 3.5f))
        }
        assertTrue("cayó al corral", w.snapshot().enemies.single().y > 3.9f)
        assertTrue(w.snapshot().doors.single().openness > 0.9f)
        w.run(8f)
        assertEquals(EnemyState.Walking, w.snapshot().enemies.single().state)
        assertTrue(w.snapshot().doors.single().openness > 0.9f)
    }

    @Test
    fun `saltar deja polvo y agarrar una moneda deja un brillo`() {
        val w = world(
            "..........",
            "..........",
            ".P..o....G",
            "##########",
        )
        w.run(0.2f, PlatformerInput(jump = true))
        assertTrue(w.snapshot().effects.any { it.kind == EffectKind.Jump })
        w.run(1f)
        w.run(0.6f, right)
        assertTrue(w.snapshot().effects.any { it.kind == EffectKind.Sparkle })
    }

    @Test
    fun `el nivel de prueba se arma`() {
        val level = TestLevel.build()
        assertEquals(64, level.width)
        assertEquals(2, level.crates.size)
        assertEquals(1, level.doors.size)
    }
}
