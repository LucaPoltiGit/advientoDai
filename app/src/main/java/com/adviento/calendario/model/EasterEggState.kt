package com.adviento.calendario.model

import kotlinx.serialization.Serializable

@Serializable
data class EasterEggState(
    val found: Set<EasterEggId> = emptySet(),
    /** El que salió en la apertura anterior, para no repetirlo. */
    val lastShown: EasterEggId? = null,
    /** El gatito uiiai ya se tocó alguna vez: desde entonces aparece bailando. */
    val uiiaiActivated: Boolean = false,
)
