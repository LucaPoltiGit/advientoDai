package com.adviento.calendario.ui.screens.stickers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adviento.calendario.domain.repository.ContentRepository
import com.adviento.calendario.domain.repository.ContentResult
import com.adviento.calendario.domain.repository.ProgressRepository
import com.adviento.calendario.stickers.StickerInspector
import com.adviento.calendario.stickers.StickerPackDefinition
import com.adviento.calendario.stickers.WhatsAppStickerRules
import com.adviento.calendario.stickers.buildStickerPacks
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class StickersViewModel(
    contentRepository: ContentRepository,
    progressRepository: ProgressRepository,
    private val inspector: StickerInspector,
    private val whatsAppInstalled: () -> Boolean,
) : ViewModel() {

    private data class Form(val addRequest: AddPackRequest? = null, val message: StickersMessage? = null)

    private val form = MutableStateFlow(Form())

    private sealed interface Catalog {
        data class Invalid(val reason: String) : Catalog
        data class Ready(val collected: List<CollectedSticker>, val packs: List<PackStatus>) : Catalog
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val catalog = combine(flow { emit(contentRepository.load()) }, progressRepository.progress, ::Pair)
        .mapLatest { (content, progress) ->
            when (content) {
                is ContentResult.Invalid -> Catalog.Invalid(content.reason)
                is ContentResult.Ready -> {
                    val packs = buildStickerPacks(content.calendar, progress)
                    Catalog.Ready(
                        collected = packs.flatMap { pack ->
                            pack.stickers.map { CollectedSticker(it.day, it.asset, it.description) }
                        },
                        packs = packs.map { inspect(it) },
                    )
                }
            }
        }

    val uiState: StateFlow<StickersUiState> = combine(catalog, form) { catalog, form ->
        when (catalog) {
            is Catalog.Invalid -> StickersUiState.ContentError(catalog.reason)
            is Catalog.Ready -> StickersUiState.Ready(
                collected = catalog.collected,
                packs = catalog.packs,
                whatsAppInstalled = whatsAppInstalled(),
                addRequest = form.addRequest,
                message = form.message,
            )
        }
    }.catch { error ->
        if (error is IOException) emit(StickersUiState.StorageError) else throw error
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StickersUiState.Loading)

    fun onAddPack(packId: String) {
        val state = uiState.value as? StickersUiState.Ready ?: return
        val pack = state.packs.firstOrNull { it.id == packId } ?: return
        if (!pack.isReady || !state.whatsAppInstalled) return
        form.update { it.copy(addRequest = AddPackRequest(pack.id, pack.name), message = null) }
    }

    fun onAddRequestHandled() = form.update { it.copy(addRequest = null) }

    fun onAddResult(message: StickersMessage) = form.update { it.copy(message = message) }

    fun onMessageShown() = form.update { it.copy(message = null) }

    private suspend fun inspect(pack: StickerPackDefinition): PackStatus {
        val stickerProblems = pack.stickers.flatMap {
            WhatsAppStickerRules.checkSticker(inspector.inspect(it.asset), it.emojis.size)
        }
        val trayProblems = WhatsAppStickerRules.checkTrayIcon(inspector.inspect(pack.trayIcon))
        return PackStatus(pack.id, pack.name, pack.stickers.size, pack.missingForMinimum, stickerProblems + trayProblems)
    }
}
