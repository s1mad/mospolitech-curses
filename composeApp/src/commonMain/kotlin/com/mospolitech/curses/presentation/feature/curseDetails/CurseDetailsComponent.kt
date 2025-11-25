package com.mospolitech.curses.presentation.feature.curseDetails

import com.arkivanov.decompose.ComponentContext
import com.mospolitech.curses.domain.model.CurseDetails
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

interface CurseDetailsComponent {
    val state: StateFlow<State>
    fun onEvent(event: Event)

    @Serializable
    data class State(
        val isLoading: Boolean = false,
        val curse: CurseDetails? = null,
        val error: AppError? = null
    )

    sealed interface Event {
        data object Load : Event
        data object NavBack : Event
        data object OpenPurchase : Event
    }

    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            curseId: String,
            onOpenPurchase: (String) -> Unit,
            navBack: () -> Unit
        ): CurseDetailsComponent
    }
}

class CurseDetailsComponentImpl(
    private val repository: CursesRepository,
    componentContext: ComponentContext,
    private val curseId: String,
    private val onOpenPurchase: (String) -> Unit,
    private val navBack: () -> Unit
) : CurseDetailsComponent, ComponentContext by componentContext {

    private val scope = componentCoroutineScope(componentContext)
    private val _state = MutableStateFlow(
        stateKeeper.consume(STATE_KEY)
            ?.let { json.decodeFromString<CurseDetailsComponent.State>(it as String) }
            ?: CurseDetailsComponent.State()
    )
    override val state: StateFlow<CurseDetailsComponent.State> = _state

    private var loadJob: Job? = null

    init {
        stateKeeper.register(STATE_KEY) {
            json.encodeToString(_state.value)
        }

        if (_state.value.curse == null) {
            loadDetails()
        }
    }

    override fun onEvent(event: CurseDetailsComponent.Event) {
        when (event) {
            CurseDetailsComponent.Event.Load -> loadDetails()
            CurseDetailsComponent.Event.NavBack -> navBack()
            CurseDetailsComponent.Event.OpenPurchase -> {
                state.value.curse?.purchaseUrl?.takeIf { it.isNotBlank() }?.let(onOpenPurchase)
            }
        }
    }

    private fun loadDetails() {
        if (_state.value.isLoading) return
        refreshDetails()
    }

    private fun refreshDetails() {
        loadJob?.cancel()
        _state.update { it.copy(isLoading = true, error = null) }
        loadJob = scope.launch {
            when (val result = repository.getCurseDetails(curseId)) {
                is AppResult.Success -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            curse = result.data,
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
        private const val STATE_KEY = "curse_details_state"
        private val json = Json { ignoreUnknownKeys = true }
    }

    class Factory(
        private val repository: CursesRepository
    ) : CurseDetailsComponent.Factory {
        override fun invoke(
            componentContext: ComponentContext,
            curseId: String,
            onOpenPurchase: (String) -> Unit,
            navBack: () -> Unit
        ): CurseDetailsComponent {
            return CurseDetailsComponentImpl(
                repository = repository,
                componentContext = componentContext,
                curseId = curseId,
                onOpenPurchase = onOpenPurchase,
                navBack = navBack
            )
        }
    }
}

