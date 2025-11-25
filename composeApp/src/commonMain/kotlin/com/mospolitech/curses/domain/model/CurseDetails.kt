package com.mospolitech.curses.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CurseDetails(
    val id: String,
    val title: String,
    val textPoints: List<Pair<String, String>>,
    val purchaseUrl: String
)

