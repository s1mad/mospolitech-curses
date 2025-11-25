package com.mospolitech.curses

import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.fade
import com.arkivanov.decompose.extensions.compose.stack.animation.plus
import com.arkivanov.decompose.extensions.compose.stack.animation.scale
import com.arkivanov.decompose.extensions.compose.stack.animation.slide
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.mospolitech.curses.di.dataModule
import com.mospolitech.curses.di.presentationModule
import com.mospolitech.curses.presentation.RootComponent
import com.mospolitech.curses.presentation.feature.categories.CategoriesContent
import com.mospolitech.curses.presentation.feature.curseDetails.CurseDetailsContent
import com.mospolitech.curses.presentation.feature.curses.CursesContent
import com.mospolitech.curses.presentation.theme.AppTheme
import org.kodein.di.DI
import org.kodein.di.instance

val appDi = DI {
    import(dataModule)
    import(presentationModule)
}

@Composable
fun App(
    rootComponent: RootComponent? = null,
) {
    val component = rootComponent ?: remember {
        val lifecycle = LifecycleRegistry()
        val componentContext: ComponentContext = DefaultComponentContext(lifecycle = lifecycle)
        lifecycle.onCreate()

        val rootFactory: RootComponent.Factory by appDi.instance<RootComponent.Factory>()
        rootFactory(
            componentContext = componentContext,
            onOpenPurchase = { url -> openUrl(url) }
        )
    }

    val childStack by component.childStack.subscribeAsState()

    AppTheme {
        Children(
            stack = childStack,
            modifier = Modifier.statusBarsPadding(),
            animation = stackAnimation(slide()),
        ) { child ->
            when (val childInstance = child.instance) {
                is RootComponent.Child.Categories -> {
                    CategoriesContent(component = childInstance.component)
                }

                is RootComponent.Child.Curses -> {
                    CursesContent(component = childInstance.component)
                }

                is RootComponent.Child.CurseDetails -> {
                    CurseDetailsContent(component = childInstance.component)
                }
            }
        }
    }
}
