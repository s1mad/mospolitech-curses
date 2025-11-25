package com.mospolitech.curses.presentation.feature.categories

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mospolitech.curses.presentation.components.CategoryCard
import com.mospolitech.curses.presentation.components.ErrorView
import com.mospolitech.curses.presentation.components.LoadingIndicator

@Composable
fun CategoriesContent(
    component: CategoriesComponent,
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
                onRetry = { component.onEvent(CategoriesComponent.Event.Load) },
                modifier = modifier.fillMaxSize()
            )
        }
        else -> {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                items(state.categories) { category ->
                    CategoryCard(
                        category = category,
                        onClick = { component.onEvent(CategoriesComponent.Event.SelectCategory(category.id)) },
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

