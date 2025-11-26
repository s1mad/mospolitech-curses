package com.mospolitech.curses.presentation.feature.categories

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.mospolitech.curses.presentation.components.CategoryCard
import com.mospolitech.curses.presentation.components.ErrorView
import com.mospolitech.curses.presentation.components.LoadingIndicator
import com.mospolitech.curses.presentation.components.MultiFabMenu
import com.mospolitech.curses.presentation.components.TopBar
import com.mospolitech.curses.presentation.theme.cardVerticalSpacing
import com.mospolitech.curses.presentation.theme.listContentPadding

@Composable
fun CategoriesContent(
    component: CategoriesComponent,
    modifier: Modifier = Modifier
) {
    val state by component.state.collectAsState()

    Scaffold(
        topBar = {
            TopBar(
                title = "Категории",
                showBackButton = false
            )
        },
        floatingActionButton = {
            MultiFabMenu(
                fabItems = state.fabItems,
                onItemClick = { url -> component.onEvent(CategoriesComponent.Event.OpenUrl(url)) }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        when {
            state.isLoading -> {
                LoadingIndicator(modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues))
            }
            state.error != null -> {
                ErrorView(
                    error = state.error!!,
                    onRetry = { component.onEvent(CategoriesComponent.Event.Load) },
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
                    items(state.categories) { category ->
                        CategoryCard(
                            category = category,
                            onClick = { component.onEvent(CategoriesComponent.Event.SelectCategory(category.id)) },
                            modifier = Modifier.cardVerticalSpacing()
                        )
                    }
                }
            }
        }
    }
}

