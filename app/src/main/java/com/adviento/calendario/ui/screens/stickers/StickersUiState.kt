package com.adviento.calendario.ui.screens.stickers

import com.adviento.calendario.stickers.StickerProblem

sealed interface StickersUiState {
    data object Loading : StickersUiState
    data class ContentError(val reason: String) : StickersUiState
    data object StorageError : StickersUiState
    data class Ready(
        val collected: List<CollectedSticker>,
        val packs: List<PackStatus>,
        val whatsAppInstalled: Boolean,
        val addRequest: AddPackRequest?,
        val message: StickersMessage?,
    ) : StickersUiState
}

data class CollectedSticker(val day: Int, val asset: String, val description: String)

data class PackStatus(
    val id: String,
    val name: String,
    val count: Int,
    val missingForMinimum: Int,
    /** Problemas de los stickers y del ícono del pack. */
    val problems: List<StickerProblem>,
) {
    val isReady: Boolean get() = missingForMinimum == 0 && problems.isEmpty()
}

data class AddPackRequest(val packId: String, val packName: String)

enum class StickersMessage { Added, Cancelled, WhatsAppMissing, AddFailed }
