package com.adviento.calendario.ui.eastereggs.art

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.adviento.calendario.ui.theme.EggPalette as P

/** Manzana roja con hojita: reemplazo de `eggs/manzana.webp`. */
internal fun DrawScope.drawApple() {
    val body = Path().apply {
        moveTo(w(0.5f), size.height * 0.34f)
        cubicTo(w(0.78f), size.height * 0.2f, w(0.98f), size.height * 0.42f, w(0.86f), size.height * 0.72f)
        cubicTo(w(0.76f), size.height * 0.96f, w(0.58f), size.height * 0.96f, w(0.5f), size.height * 0.9f)
        cubicTo(w(0.42f), size.height * 0.96f, w(0.24f), size.height * 0.96f, w(0.14f), size.height * 0.72f)
        cubicTo(w(0.02f), size.height * 0.42f, w(0.22f), size.height * 0.2f, w(0.5f), size.height * 0.34f)
        close()
    }
    shape(body, P.apple, P.appleShade)
    drawCircle(P.appleShine, w(0.06f), u(0.3f, 0.5f))
    line(P.stem, u(0.5f, 0.36f), u(0.47f, 0.16f), w(0.05f))
    val leaf = Path().apply {
        moveTo(w(0.5f), size.height * 0.22f)
        quadraticTo(w(0.62f), size.height * 0.06f, w(0.8f), size.height * 0.12f)
        quadraticTo(w(0.68f), size.height * 0.3f, w(0.5f), size.height * 0.22f)
        close()
    }
    drawPath(leaf, P.leaf)
}

/** Jabón rosado: reemplazo de `eggs/jabon.webp`. */
internal fun DrawScope.drawSoap() {
    val radius = CornerRadius(w(0.22f), w(0.22f))
    drawRoundRect(P.soapShade, topLeft = u(0.06f, 0.3f), size = Size(w(0.88f), size.height * 0.6f), cornerRadius = radius)
    drawRoundRect(P.soap, topLeft = u(0.06f, 0.22f), size = Size(w(0.88f), size.height * 0.5f), cornerRadius = radius)
    drawCircle(P.white.copy(alpha = 0.6f), w(0.05f), Offset(w(0.3f), size.height * 0.38f))
}
