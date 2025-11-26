package com.mospolitech.curses.presentation.feature.curses

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mospolitech.curses.presentation.components.CurseCard
import com.mospolitech.curses.presentation.components.ErrorView
import com.mospolitech.curses.presentation.components.LoadingIndicator
import com.mospolitech.curses.presentation.components.TopBar
import com.mospolitech.curses.presentation.theme.cardVerticalSpacing
import com.mospolitech.curses.presentation.theme.listContentPadding

@Composable
fun CursesContent(
    component: CursesComponent,
    modifier: Modifier = Modifier
) {
    val state by component.state.collectAsState()

    Scaffold(
        topBar = {
            TopBar(
                title = "Курсы",
                showBackButton = true,
                onBackClick = { component.onEvent(CursesComponent.Event.NavBack) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { },
                containerColor = Color(0xFFE63246),
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Добавить"
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        when {
            state.isLoading -> {
                LoadingIndicator(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
            state.error != null -> {
                ErrorView(
                    error = state.error!!,
                    onRetry = { component.onEvent(CursesComponent.Event.Load) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = listContentPadding()
                ) {
                    items(state.curses) { curse ->
                        CurseCard(
                            curse = curse,
                            onClick = { component.onEvent(CursesComponent.Event.SelectCurse(curse.id)) },
                            modifier = Modifier.cardVerticalSpacing()
                        )
                    }
                }
            }
        }
    }
}

