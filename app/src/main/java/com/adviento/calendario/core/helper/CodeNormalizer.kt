package com.adviento.calendario.core.helper

import java.text.Normalizer
import java.util.Locale

/** Forma comparable de un código: sin espacios ni diferencias de mayúsculas. */
fun normalizeCode(code: String): String =
    Normalizer.normalize(code, Normalizer.Form.NFC)
        .filterNot(Char::isWhitespace)
        .uppercase(Locale.ROOT)
