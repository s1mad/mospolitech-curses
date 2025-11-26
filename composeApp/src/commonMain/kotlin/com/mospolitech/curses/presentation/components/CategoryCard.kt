package com.mospolitech.curses.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mospolitech.curses.domain.model.Category
import com.mospolitech.curses.presentation.theme.Spacing

@Composable
fun CategoryCard(
    category: Category,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(Spacing.cardPadding)
    ) {
        Text(
            text = category.title,
            style = MaterialTheme.typography.headlineSmall
        )
        
        if (category.textPoints.isNotEmpty()) {
            Text(
                text = category.textPoints.joinToString(separator = " • "),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = Spacing.textSpacingLarge)
            )
        }
    }
}

