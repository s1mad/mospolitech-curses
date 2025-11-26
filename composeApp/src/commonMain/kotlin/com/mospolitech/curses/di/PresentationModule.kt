package com.mospolitech.curses.di

import com.mospolitech.curses.presentation.RootComponent
import com.mospolitech.curses.presentation.RootComponentImpl
import com.mospolitech.curses.presentation.feature.categories.CategoriesComponent
import com.mospolitech.curses.presentation.feature.categories.CategoriesComponentImpl
import com.mospolitech.curses.presentation.feature.curseDetails.CurseDetailsComponent
import com.mospolitech.curses.presentation.feature.curseDetails.CurseDetailsComponentImpl
import com.mospolitech.curses.presentation.feature.curses.CursesComponent
import com.mospolitech.curses.presentation.feature.curses.CursesComponentImpl
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.instance
import org.kodein.di.singleton

val presentationModule = DI.Module(name = "presentation") {
    bind<CategoriesComponent.Factory>() with singleton {
        CategoriesComponentImpl.Factory(
            repository = instance()
        )
    }

    bind<CursesComponent.Factory>() with singleton {
        CursesComponentImpl.Factory(
            repository = instance()
        )
    }

    bind<CurseDetailsComponent.Factory>() with singleton {
        CurseDetailsComponentImpl.Factory(
            repository = instance()
        )
    }

    bind<RootComponent.Factory>() with singleton {
        RootComponentImpl.Factory(
            repository = instance(),
            categoriesFactory = instance(),
            cursesFactory = instance(),
            curseDetailsFactory = instance()
        )
    }
}

