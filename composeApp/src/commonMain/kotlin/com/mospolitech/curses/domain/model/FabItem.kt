package com.mospolitech.curses.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class FabItem(
    val img: String,
    val url: String
)

