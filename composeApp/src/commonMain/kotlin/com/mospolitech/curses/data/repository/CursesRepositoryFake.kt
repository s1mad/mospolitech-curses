package com.mospolitech.curses.data.repository

import com.mospolitech.curses.domain.model.Category
import com.mospolitech.curses.domain.model.Curse
import com.mospolitech.curses.domain.model.CurseDetails
import com.mospolitech.curses.domain.repository.CursesRepository
import com.mospolitech.curses.domain.result.AppError
import com.mospolitech.curses.domain.result.AppResult
import io.ktor.client.HttpClient

class CursesRepositoryFake(
    @Suppress("unused")
    private val httpClient: HttpClient
) : CursesRepository {

    private val categories = listOf(
        Category(
            id = "design",
            title = "Дизайн",
            textPoints = listOf(
                "Основы композиции",
                "Цветовые схемы",
                "Работа с типографикой"
            )
        ),
        Category(
            id = "development",
            title = "Разработка",
            textPoints = listOf(
                "Kotlin Multiplatform",
                "Coroutines",
                "Compose Multiplatform"
            )
        )
    )

    private val cursesByCategory = mapOf(
        "design" to listOf(
            Curse(
                id = "design-101",
                title = "UI/UX с нуля",
                textPoints = listOf(
                    "Модуль 1" to "Основы UI",
                    "Модуль 2" to "UX исследования"
                )
            )
        ),
        "development" to listOf(
            Curse(
                id = "kmp-basics",
                title = "KMP старт",
                textPoints = listOf(
                    "Модуль 1" to "Обзор архитектуры",
                    "Модуль 2" to "Decompose и MVI"
                )
            ),
            Curse(
                id = "compose-advanced",
                title = "Compose продвинутый",
                textPoints = listOf(
                    "Модуль 1" to "Layout системы",
                    "Модуль 2" to "Анимации"
                )
            )
        )
    )

    private val curseDetails = mapOf(
        "design-101" to CurseDetails(
            id = "design-101",
            title = "UI/UX с нуля",
            textPoints = cursesByCategory.getValue("design")
                .first()
                .textPoints,
            purchaseUrl = ""
        ),
        "kmp-basics" to CurseDetails(
            id = "kmp-basics",
            title = "KMP старт",
            textPoints = cursesByCategory.getValue("development")
                .first()
                .textPoints,
            purchaseUrl = ""
        ),
        "compose-advanced" to CurseDetails(
            id = "compose-advanced",
            title = "Compose продвинутый",
            textPoints = cursesByCategory.getValue("development")
                .last()
                .textPoints,
            purchaseUrl = ""
        )
    )

    override suspend fun getCategories(): AppResult<List<Category>> {
        return AppResult.Success(categories)
    }

    override suspend fun getCurses(categoryId: String): AppResult<List<Curse>> {
        val curses = cursesByCategory[categoryId]
        return if (curses != null) {
            AppResult.Success(curses)
        } else {
            AppResult.Error(AppError("Category not found"))
        }
    }

    override suspend fun getCurseDetails(id: String): AppResult<CurseDetails> {
        val details = curseDetails[id]
        return if (details != null) {
            AppResult.Success(details)
        } else {
            AppResult.Error(AppError("Curse not found"))
        }
    }
}

