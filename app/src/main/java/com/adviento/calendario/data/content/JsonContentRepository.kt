package com.adviento.calendario.data.content

import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.model.AdventCalendar
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class JsonContentRepository(
    private val readText: () -> String,
    private val ioDispatcher: CoroutineDispatcher,
) : ContentRepository {

    override suspend fun load(): ContentResult = withContext(ioDispatcher) {
        try {
            ContentResult.Ready(Json.decodeFromString<AdventCalendar>(readText()))
        } catch (e: IOException) {
            ContentResult.Invalid(e.message.orEmpty())
        } catch (e: IllegalArgumentException) {
            // Cubre el JSON mal formado (SerializationException) y las invariantes del modelo.
            ContentResult.Invalid(e.message.orEmpty())
        }
    }
}
