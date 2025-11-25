package com.mospolitech.curses.presentation.feature.curseDetails

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mospolitech.curses.presentation.components.ErrorView
import com.mospolitech.curses.presentation.components.LoadingIndicator
import com.mospolitech.curses.presentation.components.PurchaseButton

@Composable
fun CurseDetailsContent(
    component: CurseDetailsComponent,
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
                onRetry = { component.onEvent(CurseDetailsComponent.Event.Load) },
                modifier = modifier.fillMaxSize()
            )
        }
        state.curse != null -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = state.curse!!.title,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(16.dp)
                )
                
                Divider()
                
                if (state.curse!!.textPoints.isNotEmpty()) {
                    Text(
                        text = "Программа курса",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
                    )
                    
                    state.curse!!.textPoints.forEach { (key, value) ->
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        Divider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
                
                PurchaseButton(
                    onClick = { component.onEvent(CurseDetailsComponent.Event.OpenPurchase) },
                    enabled = state.curse!!.purchaseUrl.isNotBlank()
                )
            }
        }
    }
}

