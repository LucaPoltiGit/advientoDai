package com.adviento.calendario.ui.eastereggs.art

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.adviento.calendario.ui.theme.EggPalette as P

/**
 * Búho verde, redondo y con el ceño fruncido. [EggPose.drop] es cuánto se enoja (cejas y ojos),
 * [EggPose.wave] la pata que golpea el piso y [EggPose.blink] el parpadeo.
 */
internal fun DrawScope.drawOwl(pose: EggPose) {
    val anger = pose.drop.coerceIn(0f, 1f)
    // Patas: la derecha golpetea, impaciente.
    listOf(0.4f to 0f, 0.6f to pose.wave).forEach { (x, lift) ->
        val y = 0.93f - 0.04f * lift
        shape(ovalPath(x - 0.07f, y, x + 0.07f, y + 0.06f), P.owlBeak)
    }
    // Penachos.
    listOf(-1f, 1f).forEach { side ->
        val base = 0.5f + side * 0.2f
        shape(roundedTriangle(u(base - 0.09f, 0.26f), u(base + side * 0.1f, 0.06f), u(base + 0.09f, 0.26f)), P.owlShade)
    }
    shape(ovalPath(0.16f, 0.14f, 0.84f, 0.96f), P.owl)
    // Alas apenas despegadas del cuerpo.
    shape(ovalPath(0.08f, 0.46f, 0.26f, 0.82f), P.owlShade)
    shape(ovalPath(0.74f, 0.46f, 0.92f, 0.82f), P.owlShade)
    shape(ovalPath(0.3f, 0.52f, 0.7f, 0.92f), P.owlBelly)
    listOf(0.44f to 0.7f, 0.56f to 0.7f, 0.5f to 0.8f).forEach { (x, y) -> drawArcLine(x, y) }
    // Ojos que miran fijo (pupilas hacia el centro).
    val eyeR = w(0.13f)
    listOf(-1f, 1f).forEach { side ->
        val eye = u(0.5f + side * 0.15f, 0.38f)
        shape(circlePath(eye, eyeR), P.white)
        if (pose.blink > 0.5f) {
            line(P.ink, Offset(eye.x - eyeR * 0.7f, eye.y), Offset(eye.x + eyeR * 0.7f, eye.y), w(0.025f))
        } else {
            val pupil = Offset(eye.x - side * eyeR * 0.25f, eye.y + eyeR * (0.15f + 0.1f * anger))
            drawCircle(P.pupil, eyeR * (0.48f - 0.12f * anger), pupil)
            drawCircle(P.white, eyeR * 0.12f, Offset(pupil.x + eyeR * 0.15f, pupil.y - eyeR * 0.15f))
        }
        // Ceja: más baja del lado de adentro cuanto más enojado.
        val outer = Offset(eye.x + side * eyeR * 1.05f, eye.y - eyeR * 1.15f)
        val inner = Offset(eye.x - side * eyeR * 0.9f, eye.y - eyeR * (1.05f - 0.75f * anger))
        limb(linePath(outer, inner), P.owlBrow, w(0.05f))
    }
    val beak = Path().apply {
        moveTo(w(0.44f), size.height * 0.5f)
        lineTo(w(0.56f), size.height * 0.5f)
        lineTo(w(0.5f), size.height * 0.6f)
        close()
    }
    shape(beak, P.owlBeak)
}

/** Plumita del pecho: un arquito. */
private fun DrawScope.drawArcLine(x: Float, y: Float) {
    val path = Path().apply {
        moveTo(w(x - 0.035f), size.height * y)
        quadraticTo(w(x), size.height * (y + 0.035f), w(x + 0.035f), size.height * y)
    }
    drawPath(path, P.owlShade, style = androidx.compose.ui.graphics.drawscope.Stroke(width = w(0.015f)))
}
