package com.mospolitech.curses.di

import com.mospolitech.curses.data.remote.createHttpClient
import com.mospolitech.curses.data.repository.CursesRepositoryFake
import com.mospolitech.curses.data.repository.CursesRepositoryImpl
import com.mospolitech.curses.domain.repository.CursesRepository
import io.ktor.client.HttpClient
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton

val dataModule = DI.Module(name = "data") {
    bind<HttpClient>() with singleton { createHttpClient() }

    bind<CursesRepository>() with singleton {
        CursesRepositoryFake(
            httpClient = instance()
        )
    }

//    bind<CursesRepository>(tag = "remote") with singleton {
//        CursesRepositoryImpl(
//            httpClient = instance()
//        )
//    }
}

