package com.mospolitech.curses.domain.repository

import com.mospolitech.curses.domain.model.Category
import com.mospolitech.curses.domain.model.Curse
import com.mospolitech.curses.domain.model.CurseDetails
import com.mospolitech.curses.domain.model.FabItem
import com.mospolitech.curses.domain.result.AppResult

interface CursesRepository {
    suspend fun getCategories(): AppResult<List<Category>>
    suspend fun getCurses(categoryId: String): AppResult<List<Curse>>
    suspend fun getCurseDetails(id: String): AppResult<CurseDetails>
    suspend fun getFabItems(): AppResult<List<FabItem>>
}

