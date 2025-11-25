package com.mospolitech.curses

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform