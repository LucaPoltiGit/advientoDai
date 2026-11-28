package com.adviento.calendario.data.content

import com.adviento.calendario.core.constants.FIRST_DAY
import com.adviento.calendario.core.constants.LAST_DAY
import com.adviento.calendario.core.helper.normalizeCode
import com.adviento.calendario.model.AdventCalendar
import com.adviento.calendario.model.AdventDay
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Revisa que el contenido real esté completo antes de instalar la app.
 * No corre con los tests normales. Se activa con:
 *
 *   ./gradlew testDebugUnitTest --tests "*ContenidoRealTest" -PverificarContenido
 *   ./gradlew testDebugUnitTest --tests "*ContenidoRealTest" -PverificarContenido=3   (solo días 1 a 3)
 */
class ContenidoRealTest {
    private val assets = File("src/main/assets")

    private val lastDayToCheck: Int? = when (val value = System.getProperty("adviento.verificarContenido")) {
        null, "no" -> null
        "", "true" -> LAST_DAY
        else -> value.toIntOrNull()?.coerceIn(FIRST_DAY, LAST_DAY) ?: LAST_DAY
    }

    @Test
    fun `el contenido real esta completo`() {
        assumeTrue("Se activa con -PverificarContenido", lastDayToCheck != null)
        val upTo = lastDayToCheck ?: LAST_DAY

        val calendar = try {
            Json.decodeFromString<AdventCalendar>(File(assets, "calendario.json").readText())
        } catch (e: IllegalArgumentException) {
            fail("calendario.json no se puede leer: ${e.message}")
            return
        }

        val days = calendar.days.filter { it.day <= upTo }.sortedBy { it.day }
        val problems = days.flatMap(::problemsOf) + repeatedCodes(calendar.days)
        val warnings = missingAudios()

        val report = buildString {
            appendLine()
            appendLine("=== Contenido de los días $FIRST_DAY a $upTo ===")
            days.forEach { day ->
                val mark = if (problemsOf(day).isEmpty()) "OK " else "FALTA"
                val gift = day.gift?.let { " · regalo: ${it.description}" }.orEmpty()
                appendLine("[$mark] Día ${day.day}: código ${day.code}$gift")
            }
            if (warnings.isNotEmpty()) {
                appendLine()
                appendLine("Avisos (no impiden instalar):")
                warnings.forEach { appendLine("  - $it") }
            }
            appendLine()
            if (problems.isEmpty()) {
                appendLine("Todo listo.")
            } else {
                appendLine("Problemas (${problems.size}):")
                problems.forEach { appendLine("  - $it") }
            }
        }
        println(report)
        if (problems.isNotEmpty()) fail(report)
    }

    private fun problemsOf(day: AdventDay): List<String> = buildList {
        val label = "Día ${day.day}"
        if (!File(assets, day.drawing.asset).isFile) add("$label: falta el dibujo ${day.drawing.asset}")
        day.stickers.filterNot { File(assets, it.asset).isFile }
            .forEach { add("$label: falta el sticker ${it.asset}") }
        if (normalizeCode(day.code) in mockCodes) add("$label: el código ${day.code} es el de ejemplo")

        val texts = mapOf(
            "título del dibujo" to day.drawing.title,
            "frase" to day.phrase,
            "pista" to day.hint,
            "título del vale" to day.voucher.title,
            "descripción del vale" to day.voucher.description,
        ) + day.stickers.mapIndexed { i, sticker -> "descripción del sticker ${i + 1}" to sticker.description } +
            listOfNotNull(day.gift?.let { "regalo" to it.description })
        texts.forEach { (field, text) ->
            when {
                text.isBlank() -> add("$label: $field vacío")
                text.contains("ejemplo", ignoreCase = true) -> add("$label: $field todavía es de ejemplo (\"$text\")")
            }
        }
    }

    private fun repeatedCodes(days: List<AdventDay>): List<String> =
        days.groupBy { normalizeCode(it.code) }.values.filter { it.size > 1 }.map { same ->
            "Código repetido en los días ${same.joinToString { it.day.toString() }}: ${same.first().code}"
        }

    private fun missingAudios(): List<String> = audios.filterNot { File(assets, "audios/$it").isFile }
        .map { "falta audios/$it (el easter egg anda igual, sin sonido)" }

    private companion object {
        val audios = listOf("mala_persona.mp3", "melancolico.mp3", "uiiai.mp3", "no_rey.mp3")

        val mockCodes = listOf(
            "ESTRELLA01", "MATE02", "NUBE03", "COMETA04", "FARO05", "GATO06", "LUNA07", "PINO08",
            "LIMONADA09", "BARCO10", "LIBRO11", "CAMPANA12", "HOJA13", "GUITARRA14", "PAN15",
            "BICICLETA16", "CARACOL17", "HELADO18", "MAPA19", "RELOJ20", "SOL21", "FAROL22",
            "MOÑO23", "NOCHEBUENA24",
        ).map(::normalizeCode).toSet()
    }
}
