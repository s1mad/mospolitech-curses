package com.mospolitech.curses.presentation.feature.categories

import com.arkivanov.decompose.ComponentContext
import com.mospolitech.curses.domain.model.Category
import com.mospolitech.curses.domain.repository.CursesRepository
import com.mospolitech.curses.domain.result.AppError
import com.mospolitech.curses.domain.result.AppResult
import com.mospolitech.curses.presentation.utils.componentCoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

interface CategoriesComponent {
    val state: StateFlow<State>
    fun onEvent(event: Event)

    @Serializable
    data class State(
        val isLoading: Boolean = false,
        val categories: List<Category> = emptyList(),
        val error: AppError? = null,
    )

    sealed interface Event {
        data object Load : Event
        data class SelectCategory(val id: String) : Event
        data object NavBack : Event
    }

    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            onCategorySelected: (String) -> Unit,
            navBack: () -> Unit
        ): CategoriesComponent
    }
}

class CategoriesComponentImpl(
    private val repository: CursesRepository,
    componentContext: ComponentContext,
    private val onCategorySelected: (String) -> Unit,
    private val navBack: () -> Unit
) : CategoriesComponent, ComponentContext by componentContext {

    private val scope = componentCoroutineScope(componentContext)
    private val _state = MutableStateFlow(
        stateKeeper.consume(STATE_KEY)
            ?.let { json.decodeFromString<CategoriesComponent.State>(it as String) }
            ?: CategoriesComponent.State()
    )
    override val state: StateFlow<CategoriesComponent.State> = _state

    private var loadJob: Job? = null

    init {
        stateKeeper.register(STATE_KEY) {
            json.encodeToString(_state.value)
        }

        if (_state.value.categories.isEmpty()) {
            loadCategories()
        }
    }

    override fun onEvent(event: CategoriesComponent.Event) {
        when (event) {
            CategoriesComponent.Event.Load -> loadCategories()

            is CategoriesComponent.Event.SelectCategory -> onCategorySelected(event.id)
            CategoriesComponent.Event.NavBack -> navBack()
        }
    }

    private fun loadCategories() {
        if (_state.value.isLoading) return
        refreshCategories()
    }

    private fun refreshCategories() {
        loadJob?.cancel()
        _state.update { it.copy(isLoading = true, error = null) }
        loadJob = scope.launch {
            when (val result = repository.getCategories()) {
                is AppResult.Success -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            categories = result.data,
                            error = null
                        )
                    }
                }

                is AppResult.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = result.error
                        )
                    }
                }
            }
        }
    }

    private companion object {
        private const val STATE_KEY = "categories_state"
        private val json = Json { ignoreUnknownKeys = true }
    }

    class Factory(
        private val repository: CursesRepository
    ) : CategoriesComponent.Factory {
        override fun invoke(
            componentContext: ComponentContext,
            onCategorySelected: (String) -> Unit,
            navBack: () -> Unit
        ): CategoriesComponent {
            return CategoriesComponentImpl(
                repository = repository,
                componentContext = componentContext,
                onCategorySelected = onCategorySelected,
                navBack = navBack
            )
        }
    }
}

