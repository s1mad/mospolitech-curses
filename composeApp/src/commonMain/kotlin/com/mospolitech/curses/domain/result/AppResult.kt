package com.mospolitech.curses.domain.result

import kotlinx.serialization.Serializable

@Serializable
sealed class AppResult<out T> {

    @Serializable
    data class Success<T>(val data: T) : AppResult<T>()
    @Serializable
    data class Error(val error: AppError) : AppResult<Nothing>()

    inline fun onSuccess(action: (value: T) -> Unit): AppResult<T> {
        if (this is Success) action(data)
        return this
    }

    inline fun onError(action: (error: AppError) -> Unit): AppResult<T> {
        if (this is Error) action(error)
        return this
    }
}

