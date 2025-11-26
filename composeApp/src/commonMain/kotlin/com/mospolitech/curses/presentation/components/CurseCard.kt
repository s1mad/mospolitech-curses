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
import com.mospolitech.curses.domain.model.Curse
import com.mospolitech.curses.presentation.theme.Spacing

@Composable
fun CurseCard(
    curse: Curse,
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
            text = curse.title,
            style = MaterialTheme.typography.headlineSmall
        )

        if (curse.textPoints.isNotEmpty()) {
            Column(modifier = Modifier.padding(top = Spacing.textSpacingLarge)) {
                curse.textPoints.take(2).forEach { (key, value) ->
                    Text(
                        text = "$key: $value",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = Spacing.textSpacingSmall)
                    )
                }
                if (curse.textPoints.size > 2) {
                    Text(
                        text = "...",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
