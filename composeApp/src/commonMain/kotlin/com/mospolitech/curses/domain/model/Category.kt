package com.mospolitech.curses.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val title: String,
    val textPoints: List<String>
)

