package com.mospolitech.curses.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mospolitech.curses.domain.model.FabItem
import com.mospolitech.curses.presentation.theme.Spacing
import com.seiko.imageloader.model.ImageAction
import com.seiko.imageloader.rememberImageAction
import com.seiko.imageloader.rememberImagePainter

@Composable
fun MultiFabMenu(
    fabItems: List<FabItem>,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (fabItems.isEmpty()) return

    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(Spacing.cardPadding),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(Spacing.listItemSpacing, Alignment.Bottom)
    ) {
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(expandFrom = Alignment.Bottom) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.listItemSpacing, Alignment.Bottom),
                horizontalAlignment = Alignment.End
            ) {
                fabItems.forEach { item ->
                    FabImageItem(
                        url = item.img,
                        onClick = {
                            onItemClick(item.url)
                        }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { isExpanded = !isExpanded },
            containerColor = if (isExpanded) Color(0xFFE63246) else Color(0xFFE63246),
            contentColor = Color.White,
            modifier = Modifier.size(56.dp)
        ) {
            Icon(
                imageVector = if (isExpanded) Icons.Default.Close else Icons.Default.Add,
                contentDescription = if (isExpanded) "Закрыть" else "Открыть",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun FabImageItem(
    url: String,
    onClick: () -> Unit,
) {
    val action by rememberImageAction(url)

    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(enabled = action is ImageAction.Success) {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        when (action) {
            is ImageAction.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            }

            is ImageAction.Success -> {
                Image(
                    painter = rememberImagePainter(url),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            }

            is ImageAction.Failure -> {
                Icon(
                    imageVector = Icons.Rounded.QuestionMark,
                    contentDescription = "?"
                )
            }
        }
    }
}


