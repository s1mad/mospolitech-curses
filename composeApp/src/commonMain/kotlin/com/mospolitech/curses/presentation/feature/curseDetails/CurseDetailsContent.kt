package com.mospolitech.curses.presentation.feature.curseDetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.mospolitech.curses.presentation.components.ErrorView
import com.mospolitech.curses.presentation.components.LoadingIndicator
import com.mospolitech.curses.presentation.components.TopBar
import com.mospolitech.curses.presentation.theme.Spacing

@Composable
fun CurseDetailsContent(
    component: CurseDetailsComponent,
    modifier: Modifier = Modifier
) {
    val state by component.state.collectAsState()

    Scaffold(
        topBar = {
            TopBar(
                title = "Детали курса",
                showBackButton = true,
                onBackClick = { component.onEvent(CurseDetailsComponent.Event.NavBack) }
            )
        },
        bottomBar = {
            if (state.curse?.purchaseUrl?.isNotBlank() == true) {
                Button(
                    onClick = { component.onEvent(CurseDetailsComponent.Event.OpenPurchase) },
                    shape = RectangleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(Spacing.buttonHeight)
                        .padding(
                            horizontal = Spacing.buttonPaddingHorizontal,
                            vertical = Spacing.buttonPaddingVertical
                        ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E1E1E),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF1E1E1E).copy(alpha = 0.6f),
                        disabledContentColor = Color.White.copy(alpha = 0.6f)
                    )
                ) {
                    Text(
                        text = "Купить курс",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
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
                    onRetry = { component.onEvent(CurseDetailsComponent.Event.Load) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }
            state.curse != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = Spacing.screenPaddingHorizontal)
                        .padding(
                            top = paddingValues.calculateTopPadding() + Spacing.screenPaddingVertical,
                            bottom = paddingValues.calculateBottomPadding() + Spacing.screenPaddingVertical
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(bottom = Spacing.cardBottomSpacing)
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface),
                    ) {
                        Text(
                            text = state.curse!!.title,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(Spacing.cardPadding)
                        )
                    }
                    
                    if (state.curse!!.textPoints.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .padding(bottom = Spacing.cardBottomSpacing)
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface),
                        ) {
                            Column(
                                modifier = Modifier.padding(Spacing.cardPadding)
                            ) {
                                Text(
                                    text = "Программа курса",
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.padding(bottom = Spacing.sectionSpacing)
                                )

                                state.curse!!.textPoints.forEachIndexed { index, (key, value) ->
                                    Column(
                                        modifier = Modifier.padding(
                                            bottom = if (index < state.curse!!.textPoints.size - 1) Spacing.sectionSpacing else 0.dp
                                        )
                                    ) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = value,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.padding(top = Spacing.textSpacingMedium)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

