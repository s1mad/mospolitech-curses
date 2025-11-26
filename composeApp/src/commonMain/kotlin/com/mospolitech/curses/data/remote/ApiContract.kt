package com.mospolitech.curses.data.remote

object ApiContract {
    const val BASE_URL = ""
    private const val CATEGORIES_PATH = ""
    private const val CURSES_PATH = ""
    private const val CURSE_DETAILS_PATH = ""
    private const val FAB_ITEMS_PATH = ""

    fun categories(): String = BASE_URL + CATEGORIES_PATH

    fun curses(categoryId: String): String = buildString {
        append(BASE_URL)
        append(CURSES_PATH)
        append("/")
        append(categoryId)
    }

    fun curseDetails(id: String): String = buildString {
        append(BASE_URL)
        append(CURSE_DETAILS_PATH)
        append("/")
        append(id)
    }

    fun fabItems(): String = BASE_URL + FAB_ITEMS_PATH
}

