package com.mospolitech.curses.data.repository

import com.mospolitech.curses.data.remote.ApiContract
import com.mospolitech.curses.domain.model.Category
import com.mospolitech.curses.domain.model.Curse
import com.mospolitech.curses.domain.model.CurseDetails
import com.mospolitech.curses.domain.model.FabItem
import com.mospolitech.curses.domain.repository.CursesRepository
import com.mospolitech.curses.domain.result.AppError
import com.mospolitech.curses.domain.result.AppResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class CursesRepositoryImpl(
    private val httpClient: HttpClient
) : CursesRepository {

    override suspend fun getCategories(): AppResult<List<Category>> {
        return request { httpClient.get(ApiContract.categories()).body() }
    }

    override suspend fun getCurses(categoryId: String): AppResult<List<Curse>> {
        return request { httpClient.get(ApiContract.curses(categoryId)).body() }
    }

    override suspend fun getCurseDetails(id: String): AppResult<CurseDetails> {
        return request { httpClient.get(ApiContract.curseDetails(id)).body() }
    }

    override suspend fun getFabItems(): AppResult<List<FabItem>> {
        return request { httpClient.get(ApiContract.fabItems()).body() }
    }

    private suspend inline fun <T> request(crossinline block: suspend () -> T): AppResult<T> {
        return try {
            AppResult.Success(block())
        } catch (error: Exception) {
            AppResult.Error(
                AppError(
                    message = error.message ?: "Unknown error"
                )
            )
        }
    }
}

