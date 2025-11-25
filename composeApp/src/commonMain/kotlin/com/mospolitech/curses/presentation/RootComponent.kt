package com.mospolitech.curses.presentation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.push
import com.arkivanov.decompose.value.Value
import com.mospolitech.curses.presentation.feature.categories.CategoriesComponent
import com.mospolitech.curses.presentation.feature.curseDetails.CurseDetailsComponent
import com.mospolitech.curses.presentation.feature.curses.CursesComponent
import kotlinx.serialization.Serializable

interface RootComponent {
    val childStack: Value<ChildStack<Config, Child>>

    sealed interface Child {
        data class Categories(val component: CategoriesComponent) : Child
        data class Curses(val component: CursesComponent) : Child
        data class CurseDetails(val component: CurseDetailsComponent) : Child
    }

    @Serializable
    sealed interface Config {
        @Serializable
        data object Categories : Config

        @Serializable
        data class Curses(val categoryId: String) : Config

        @Serializable
        data class CurseDetails(val curseId: String) : Config
    }

    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            onOpenPurchase: (String) -> Unit
        ): RootComponent
    }
}

class RootComponentImpl(
    componentContext: ComponentContext,
    private val categoriesFactory: CategoriesComponent.Factory,
    private val cursesFactory: CursesComponent.Factory,
    private val curseDetailsFactory: CurseDetailsComponent.Factory,
    private val onOpenPurchase: (String) -> Unit
) : RootComponent, ComponentContext by componentContext {

    private val navigation = StackNavigation<RootComponent.Config>()

    override val childStack: Value<ChildStack<RootComponent.Config, RootComponent.Child>> =
        childStack(
            source = navigation,
            serializer = RootComponent.Config.serializer(),
            initialConfiguration = RootComponent.Config.Categories,
            handleBackButton = true,
            childFactory = ::createChild
        )

    private fun createChild(
        config: RootComponent.Config,
        childContext: ComponentContext
    ): RootComponent.Child {
        return when (config) {
            RootComponent.Config.Categories -> RootComponent.Child.Categories(
                categoriesFactory(
                    componentContext = childContext,
                    onCategorySelected = { categoryId ->
                        navigation.push(RootComponent.Config.Curses(categoryId))
                    },
                    navBack = { navigation.pop() }
                )
            )

            is RootComponent.Config.Curses -> RootComponent.Child.Curses(
                cursesFactory(
                    componentContext = childContext,
                    categoryId = config.categoryId,
                    onCurseSelected = { curseId ->
                        navigation.push(RootComponent.Config.CurseDetails(curseId))
                    },
                    navBack = { navigation.pop() }
                )
            )

            is RootComponent.Config.CurseDetails -> RootComponent.Child.CurseDetails(
                curseDetailsFactory(
                    componentContext = childContext,
                    curseId = config.curseId,
                    onOpenPurchase = onOpenPurchase,
                    navBack = { navigation.pop() }
                )
            )
        }
    }

    class Factory(
        private val categoriesFactory: CategoriesComponent.Factory,
        private val cursesFactory: CursesComponent.Factory,
        private val curseDetailsFactory: CurseDetailsComponent.Factory
    ) : RootComponent.Factory {
        override fun invoke(
            componentContext: ComponentContext,
            onOpenPurchase: (String) -> Unit
        ): RootComponent {
            return RootComponentImpl(
                componentContext = componentContext,
                categoriesFactory = categoriesFactory,
                cursesFactory = cursesFactory,
                curseDetailsFactory = curseDetailsFactory,
                onOpenPurchase = onOpenPurchase
            )
        }
    }
}

