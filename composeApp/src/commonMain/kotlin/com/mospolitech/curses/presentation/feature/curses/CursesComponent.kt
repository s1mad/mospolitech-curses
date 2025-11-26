package com.mospolitech.curses.presentation.feature.curses

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.instancekeeper.InstanceKeeper
import com.arkivanov.essenty.instancekeeper.getOrCreate
import com.mospolitech.curses.domain.model.Curse
import com.mospolitech.curses.domain.model.FabItem
import com.mospolitech.curses.domain.repository.CursesRepository
import com.mospolitech.curses.domain.result.AppError
import com.mospolitech.curses.domain.result.AppResult
import com.mospolitech.curses.presentation.utils.componentCoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

interface CursesComponent {
    val state: StateFlow<State>
    fun onEvent(event: Event)

    @Serializable
    data class State(
        val isLoading: Boolean = false,
        val curses: List<Curse> = emptyList(),
        val fabItems: List<FabItem> = emptyList(),
        val error: AppError? = null
    )

    sealed interface Event {
        data object Load : Event
        data class SelectCurse(val id: String) : Event
        data class OpenUrl(val url: String) : Event
        data object NavBack : Event
    }

    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            categoryId: String,
            fabItems: List<FabItem>,
            onCurseSelected: (String) -> Unit,
            onOpenUrl: (String) -> Unit,
            navBack: () -> Unit
        ): CursesComponent
    }
}

class CursesComponentImpl(
    private val repository: CursesRepository,
    componentContext: ComponentContext,
    private val categoryId: String,
    private val fabItems: List<FabItem>,
    private val onCurseSelected: (String) -> Unit,
    private val onOpenUrl: (String) -> Unit,
    private val navBack: () -> Unit
) : CursesComponent, ComponentContext by componentContext {

    private val scope = componentCoroutineScope()

    private class SavedState : InstanceKeeper.Instance {
        val state = MutableStateFlow(CursesComponent.State())
    }

    private val savedState = instanceKeeper.getOrCreate { SavedState() }
    private val _state = savedState.state
    override val state: StateFlow<CursesComponent.State> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        _state.update { it.copy(fabItems = fabItems) }
        if (_state.value.curses.isEmpty()) {
            loadCurses()
        }
    }

    override fun onEvent(event: CursesComponent.Event) {
        when (event) {
            CursesComponent.Event.Load -> loadCurses()

            is CursesComponent.Event.SelectCurse -> onCurseSelected(event.id)
            is CursesComponent.Event.OpenUrl -> onOpenUrl(event.url)
            CursesComponent.Event.NavBack -> navBack()
        }
    }

    private fun loadCurses() {
        if (_state.value.isLoading) return
        refreshCurses()
    }

    private fun refreshCurses() {
        loadJob?.cancel()
        _state.update { it.copy(isLoading = true, error = null) }
        loadJob = scope.launch {
            when (val result = repository.getCurses(categoryId)) {
                is AppResult.Success -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            curses = result.data,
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

    class Factory(
        private val repository: CursesRepository
    ) : CursesComponent.Factory {
        override fun invoke(
            componentContext: ComponentContext,
            categoryId: String,
            fabItems: List<FabItem>,
            onCurseSelected: (String) -> Unit,
            onOpenUrl: (String) -> Unit,
            navBack: () -> Unit
        ): CursesComponent {
            return CursesComponentImpl(
                repository = repository,
                componentContext = componentContext,
                categoryId = categoryId,
                fabItems = fabItems,
                onCurseSelected = onCurseSelected,
                onOpenUrl = onOpenUrl,
                navBack = navBack
            )
        }
    }
}

