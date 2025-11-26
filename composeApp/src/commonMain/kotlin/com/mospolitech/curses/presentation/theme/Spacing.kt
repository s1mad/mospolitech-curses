package com.mospolitech.curses.presentation.theme

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

object Spacing {
    val cardPadding = 16.dp
    val cardVerticalSpacing = 4.dp
    val listContentPaddingHorizontal = 16.dp
    val listContentPaddingVertical = 14.dp
    val listItemSpacing = 8.dp
    val textSpacingSmall = 2.dp
    val textSpacingMedium = 4.dp
    val textSpacingLarge = 8.dp
    val textSpacingExtraLarge = 16.dp
    val screenPaddingHorizontal = 16.dp
    val screenPaddingVertical = 16.dp
    val buttonPaddingHorizontal = 24.dp
    val buttonPaddingVertical = 12.dp
    val buttonHeight = 80.dp
    val cardBottomSpacing = 8.dp
    val sectionSpacing = 16.dp
}

fun Modifier.cardPadding() = padding(Spacing.cardPadding)

fun Modifier.cardVerticalSpacing() = padding(vertical = Spacing.cardVerticalSpacing)

fun Modifier.cardBottomSpacing() = padding(bottom = Spacing.cardBottomSpacing)

fun Modifier.textSpacingSmall() = padding(vertical = Spacing.textSpacingSmall)

fun Modifier.textSpacingMedium() = padding(top = Spacing.textSpacingMedium)

fun Modifier.textSpacingLarge() = padding(top = Spacing.textSpacingLarge)

fun Modifier.textSpacingExtraLarge() = padding(top = Spacing.textSpacingExtraLarge)

fun screenPaddingHorizontal() = Spacing.screenPaddingHorizontal

fun screenPaddingVertical() = Spacing.screenPaddingVertical

fun sectionSpacing() = Spacing.sectionSpacing

fun listContentPadding() = PaddingValues(
    horizontal = Spacing.listContentPaddingHorizontal,
    vertical = Spacing.listContentPaddingVertical
)

