package com.mospolitech.curses.presentation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.push
import com.arkivanov.decompose.value.Value
import com.mospolitech.curses.domain.model.FabItem
import com.mospolitech.curses.domain.repository.CursesRepository
import com.mospolitech.curses.domain.result.AppResult
import com.mospolitech.curses.presentation.feature.categories.CategoriesComponent
import com.mospolitech.curses.presentation.feature.curseDetails.CurseDetailsComponent
import com.mospolitech.curses.presentation.feature.curses.CursesComponent
import com.mospolitech.curses.presentation.utils.componentCoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

interface RootComponent {
    val childStack: Value<ChildStack<Config, Child>>
    val fabItems: List<FabItem>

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
    private val repository: CursesRepository,
    private val categoriesFactory: CategoriesComponent.Factory,
    private val cursesFactory: CursesComponent.Factory,
    private val curseDetailsFactory: CurseDetailsComponent.Factory,
    private val onOpenPurchase: (String) -> Unit
) : RootComponent, ComponentContext by componentContext {

    private val scope = componentCoroutineScope()
    private val navigation = StackNavigation<RootComponent.Config>()

    private val _fabItems = MutableStateFlow<List<FabItem>>(emptyList())
    override val fabItems: List<FabItem> get() = _fabItems.value

    init {
        loadFabItems()
    }

    private fun loadFabItems() {
        scope.launch {
            when (val result = repository.getFabItems()) {
                is AppResult.Success -> {
                    _fabItems.value = result.data
                }
                is AppResult.Error -> {
                    _fabItems.value = emptyList()
                }
            }
        }
    }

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
                    fabItems = fabItems,
                    onCategorySelected = { categoryId ->
                        navigation.push(RootComponent.Config.Curses(categoryId))
                    },
                    onOpenUrl = { url -> onOpenPurchase(url) },
                    navBack = { navigation.pop() }
                )
            )

            is RootComponent.Config.Curses -> RootComponent.Child.Curses(
                cursesFactory(
                    componentContext = childContext,
                    categoryId = config.categoryId,
                    fabItems = fabItems,
                    onCurseSelected = { curseId ->
                        navigation.push(RootComponent.Config.CurseDetails(curseId))
                    },
                    onOpenUrl = { url -> onOpenPurchase(url) },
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
        private val repository: CursesRepository,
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
                repository = repository,
                categoriesFactory = categoriesFactory,
                cursesFactory = cursesFactory,
                curseDetailsFactory = curseDetailsFactory,
                onOpenPurchase = onOpenPurchase
            )
        }
    }
}

