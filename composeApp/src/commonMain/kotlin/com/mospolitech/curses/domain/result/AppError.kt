package com.mospolitech.curses.domain.result

import kotlinx.serialization.Serializable

@Serializable
data class AppError(
    val message: String,
)

