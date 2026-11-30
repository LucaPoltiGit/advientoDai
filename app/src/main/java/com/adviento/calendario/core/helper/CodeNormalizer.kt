package com.adviento.calendario.core.helper

import java.text.Normalizer
import java.util.Locale

private val COMBINING_MARKS = Regex("\\p{Mn}+")

/**
 * Forma comparable de un código: sin espacios, sin tildes ni diéresis y sin diferencias de
 * mayúsculas. Así "Ñandú", "nandu" y "ÑANDU" valen lo mismo.
 */
fun normalizeCode(code: String): String =
    Normalizer.normalize(code, Normalizer.Form.NFD)
        .replace(COMBINING_MARKS, "")
        .filterNot(Char::isWhitespace)
        .uppercase(Locale.ROOT)
