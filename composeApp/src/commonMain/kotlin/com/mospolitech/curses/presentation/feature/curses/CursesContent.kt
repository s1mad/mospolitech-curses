package com.mospolitech.curses.presentation.feature.curses

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mospolitech.curses.presentation.components.CurseCard
import com.mospolitech.curses.presentation.components.ErrorView
import com.mospolitech.curses.presentation.components.LoadingIndicator

@Composable
fun CursesContent(
    component: CursesComponent,
    modifier: Modifier = Modifier
) {
    val state by component.state.collectAsState()

    when {
        state.isLoading -> {
            LoadingIndicator(modifier = modifier.fillMaxSize())
        }
        state.error != null -> {
            ErrorView(
                error = state.error!!,
                onRetry = { component.onEvent(CursesComponent.Event.Load) },
                modifier = modifier.fillMaxSize()
            )
        }
        else -> {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                item {
                    Text(
                        text = "Курсы",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
                
                items(state.curses) { curse ->
                    CurseCard(
                        curse = curse,
                        onClick = { component.onEvent(CursesComponent.Event.SelectCurse(curse.id)) },
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

