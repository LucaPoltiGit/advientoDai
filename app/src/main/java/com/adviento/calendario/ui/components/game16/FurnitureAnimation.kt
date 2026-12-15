package com.adviento.calendario.ui.components.game16

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.adviento.calendario.model.house.FurnitureKind
import com.adviento.calendario.model.house.Resident
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val TAG = "FurnitureAnimation"
private const val INDEX = "house/animations.json"

/**
 * La animación de usar un mueble: una hoja con [columns] cuadros por fila, de [frameSize] px y fondo
 * transparente. [intro] se ve una vez (llega, se acuesta) y [loop] se repite (sigue durmiendo); cada una a
 * su velocidad, en cuadros por segundo.
 */
@Serializable
data class FurnitureAnimation(
    val asset: String,
    val columns: Int,
    val frameSize: Int,
    val intro: List<Int>,
    val loop: List<Int>,
    val fps: Float,
    val loopFps: Float,
) {
    fun frameAt(seconds: Float): Int {
        val introSeconds = intro.size / fps
        return if (seconds < introSeconds) {
            intro[(seconds * fps).toInt().coerceAtMost(intro.lastIndex)]
        } else {
            loop[((seconds - introSeconds) * loopFps).toInt() % loop.size]
        }
    }
}

/** Todas las animaciones, por mueble; si cada gato tiene la suya, por `<mueble>_<habitante>`. */
class FurnitureAnimations(private val byKey: Map<String, FurnitureAnimation> = emptyMap()) {
    fun of(kind: FurnitureKind, resident: Resident): FurnitureAnimation? =
        byKey["${kind.key}_${resident.name.lowercase()}"] ?: byKey[kind.key]

    /** Los muebles que tienen al menos una. */
    val kinds: Set<FurnitureKind> =
        FurnitureKind.entries.filterTo(HashSet()) { kind -> Resident.entries.any { of(kind, it) != null } }
}

@Serializable
private class AnimationIndex(val animations: Map<String, FurnitureAnimation> = emptyMap())

private val json = Json { ignoreUnknownKeys = true }

/** Los muebles que tienen animación (las arma `scripts/preparar_animaciones_casa.py`); vacío mientras carga. */
@Composable
fun rememberFurnitureAnimations(): FurnitureAnimations {
    val context = LocalContext.current.applicationContext
    val animations by produceState(FurnitureAnimations()) { value = loadIndex(context) }
    return animations
}

/** La hoja de [animation], o `null` mientras carga. */
@Composable
fun rememberAnimationSheet(animation: FurnitureAnimation): ImageBitmap? {
    val context = LocalContext.current.applicationContext
    val sheet by produceState<ImageBitmap?>(null, animation) {
        value = withContext(Dispatchers.IO) {
            try {
                context.assets.open(animation.asset).use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
            } catch (e: IOException) {
                Log.w(TAG, "No se pudo leer ${animation.asset}", e)
                null
            }
        }
    }
    return sheet
}

private suspend fun loadIndex(context: Context): FurnitureAnimations = withContext(Dispatchers.IO) {
    try {
        val text = context.assets.open(INDEX).bufferedReader().use { it.readText() }
        FurnitureAnimations(json.decodeFromString(AnimationIndex.serializer(), text).animations)
    } catch (e: IOException) {
        Log.w(TAG, "No se pudo leer $INDEX", e)
        FurnitureAnimations()
    } catch (e: SerializationException) {
        Log.w(TAG, "$INDEX ilegible", e)
        FurnitureAnimations()
    }
}
