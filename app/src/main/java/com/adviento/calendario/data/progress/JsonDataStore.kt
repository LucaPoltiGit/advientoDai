package com.adviento.calendario.data.progress

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import com.adviento.calendario.model.AppSettings
import com.adviento.calendario.model.EasterEggState
import com.adviento.calendario.model.TesterSettings
import com.adviento.calendario.model.TreeState
import com.adviento.calendario.model.game16.GameProgress
import com.adviento.calendario.model.house.HouseState
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

internal fun progressDataStore(file: File, scope: CoroutineScope): DataStore<ProgressDto> =
    jsonDataStore(file, scope, ProgressDto.serializer(), ProgressDto())

internal fun testerSettingsDataStore(file: File, scope: CoroutineScope): DataStore<TesterSettings> =
    jsonDataStore(file, scope, TesterSettings.serializer(), TesterSettings())

internal fun appSettingsDataStore(file: File, scope: CoroutineScope): DataStore<AppSettings> =
    jsonDataStore(file, scope, AppSettings.serializer(), AppSettings())

internal fun easterEggDataStore(file: File, scope: CoroutineScope): DataStore<EasterEggState> =
    jsonDataStore(file, scope, EasterEggState.serializer(), EasterEggState())

internal fun treeDataStore(file: File, scope: CoroutineScope): DataStore<TreeState> =
    jsonDataStore(file, scope, TreeState.serializer(), TreeState())

internal fun gameProgressDataStore(file: File, scope: CoroutineScope): DataStore<GameProgress> =
    jsonDataStore(file, scope, GameProgress.serializer(), GameProgress())

internal fun houseDataStore(file: File, scope: CoroutineScope): DataStore<HouseState> =
    jsonDataStore(file, scope, HouseState.serializer(), HouseState())

private fun <T> jsonDataStore(
    file: File,
    scope: CoroutineScope,
    serializer: KSerializer<T>,
    defaultValue: T,
): DataStore<T> = DataStoreFactory.create(
    serializer = JsonSerializer(serializer, defaultValue),
    corruptionHandler = ReplaceFileCorruptionHandler {
        backUpCorruptFile(file)
        defaultValue
    },
    scope = scope,
    produceFile = { file },
)

/** Guarda el archivo ilegible al lado del original para poder rescatarlo a mano. */
private fun backUpCorruptFile(file: File) {
    val backup = File.createTempFile("${file.name}.corrupt-", ".bak", file.absoluteFile.parentFile)
    file.copyTo(backup, overwrite = true)
}

private class JsonSerializer<T>(
    private val serializer: KSerializer<T>,
    override val defaultValue: T,
) : Serializer<T> {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun readFrom(input: InputStream): T = try {
        json.decodeFromString(serializer, input.readBytes().decodeToString())
    } catch (e: SerializationException) {
        throw CorruptionException("JSON ilegible", e)
    }

    override suspend fun writeTo(t: T, output: OutputStream) {
        output.write(json.encodeToString(serializer, t).encodeToByteArray())
    }
}
