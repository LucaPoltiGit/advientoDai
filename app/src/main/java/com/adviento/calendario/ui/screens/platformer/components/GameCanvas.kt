package com.adviento.calendario.ui.screens.platformer.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.adviento.calendario.domain.platformer.PlatformerCharacter
import com.adviento.calendario.domain.platformer.PlatformerLevel
import com.adviento.calendario.domain.platformer.PlatformerScene
import com.adviento.calendario.domain.platformer.PlatformerSnapshot
import com.adviento.calendario.ui.components.rememberReducedMotion
import com.adviento.calendario.ui.theme.PlatformerColors
import kotlin.math.exp
import com.adviento.calendario.ui.components.game16.CharacterArt
import com.adviento.calendario.ui.components.game16.SceneArt
import com.adviento.calendario.ui.components.game16.StripArt
import com.adviento.calendario.ui.components.game16.drawCharacter

/** Cuántos bloques de alto se ven en pantalla. */
private const val VIEW_ROWS = 8.5f

/** Dibuja un cuadro del juego: fondo, bloques, objetos, personaje y adornos de adelante. */
@Composable
fun GameCanvas(
    level: PlatformerLevel,
    snapshot: PlatformerSnapshot,
    scene: SceneArt?,
    objects: Map<String, StripArt>,
    character: PlatformerCharacter,
    characterArt: CharacterArt?,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotion()
    val followCamera = remember(level, character) { FollowCamera() }
    Canvas(modifier) {
        val camera = followCamera.update(this, level, snapshot, reducedMotion)
        drawRect(PlatformerColors.sky)
        if (scene != null) {
            drawBackdrop(scene, camera, level.width, groundRow = level.height - 2)
            drawDecorations(level.decorations, scene, camera, front = false)
            // Bruma entre el decorado y el nivel: separa lo que se toca de lo que no.
            if (level.scene == PlatformerScene.Warehouse) drawRect(PlatformerColors.warehouseHaze)
            if (level.scene == PlatformerScene.Yard) drawPits(level, camera, PlatformerColors.yardPit)
            drawTiles(level, scene, camera)
        }
        drawObjects(level, snapshot, camera, objects, reducedMotion)
        drawPlayer(snapshot, character, characterArt, camera)
        for (fx in snapshot.effects) {
            drawEffectArt(objects, fx, camera.sx(fx.x), camera.sy(fx.y), camera.unit, snapshot.time)
        }
        if (scene != null) drawDecorations(level.decorations, scene, camera, front = true)
    }
}

/**
 * Cámara que sigue al personaje un poco adelantada hacia donde mira. Al darse vuelta, ese adelanto
 * cambia de a poco (si no, el fondo salta de golpe). Guarda su estado entre cuadros.
 */
private class FollowCamera {
    private var lead = Float.NaN
    private var lastTime = 0f

    fun update(scope: DrawScope, level: PlatformerLevel, snapshot: PlatformerSnapshot, reducedMotion: Boolean): Camera {
        val unit = scope.size.height / VIEW_ROWS
        val viewW = scope.size.width / unit
        val p = snapshot.player
        val target = if (p.facingRight) 0.38f else 0.62f
        val dt = (snapshot.time - lastTime).coerceIn(0f, 0.1f)
        lastTime = snapshot.time
        // Se acerca al adelanto pedido de forma exponencial: tarda ~0,6 s en dar la vuelta.
        lead = if (lead.isNaN() || reducedMotion) target else lead + (target - lead) * (1f - exp(-dt * LEAD_SPEED))
        val x = (p.x + p.width / 2 - viewW * lead).coerceIn(0f, (level.width - viewW).coerceAtLeast(0f))
        // En vertical queda abajo y solo sube si el personaje se acerca al borde de arriba (no se sacude al saltar).
        val maxY = (level.height - VIEW_ROWS).coerceAtLeast(0f)
        val y = minOf(maxY, p.y - 1.5f).coerceIn(0f, maxY)
        return Camera(x, y, unit)
    }
}

private const val LEAD_SPEED = 4.5f

private fun DrawScope.drawObjects(
    level: PlatformerLevel,
    s: PlatformerSnapshot,
    camera: Camera,
    objects: Map<String, StripArt>,
    reducedMotion: Boolean,
) {
    val u = camera.unit
    for (c in s.coins) drawCoin(objects["coin"]?.bitmap, camera.sx(c.x.toFloat()), camera.sy(c.y.toFloat()), u, s.time, c.collectedAt, reducedMotion)
    drawGoalArt(objects, camera.sx(level.goal.x.toFloat()), camera.sy(level.goal.y - 1f), u, s.time, s.wonTime)
    for (cp in s.checkpoints) drawCheckpointArt(objects, cp, camera.sx(cp.x.toFloat()), camera.sy(cp.y + 1f), u, s.time)
    for (b in s.buttons) drawButtonArt(objects, camera.sx(b.x.toFloat()), camera.sy(b.y.toFloat()), u, b.color, b.pressed)
    for (d in s.doors) drawDoorArt(objects, camera.sx(d.x.toFloat()), camera.sy(d.y - 2f), u, d.color, d.openness)
    for (c in s.crates) drawCrateArt(objects, level.scene, camera.sx(c.x), camera.sy(c.y), u)
    for (f in s.fragileCrates) drawFragileArt(objects, camera.sx(f.x), camera.sy(f.y), u, f.breakTime)
    for (e in s.enemies) drawPelusaArt(objects, e, camera.sx(e.x), camera.sy(e.y), e.size * u, s.time)
}

private fun DrawScope.drawPlayer(s: PlatformerSnapshot, character: PlatformerCharacter, art: CharacterArt?, camera: Camera) {
    val p = s.player
    // Parpadea mientras no lo pueden lastimar.
    val alpha = if (p.invulnerable && ((s.time * 12f).toInt() % 2 == 0)) 0.35f else 1f
    val centerX = camera.sx(p.x + p.width / 2)
    val bottom = camera.sy(p.y + p.height)
    if (art?.idle == null) {
        drawCircle(PlatformerColors.ink, camera.unit * 0.4f, Offset(centerX, bottom - camera.unit * 0.4f), alpha = alpha)
        return
    }
    drawCharacter(art, character, p.pose, p.poseTime, p.vy, centerX, bottom, camera.unit, p.facingRight, alpha)
}
