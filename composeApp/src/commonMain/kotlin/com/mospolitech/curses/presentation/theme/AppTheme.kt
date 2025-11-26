package com.mospolitech.curses.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1E3A8A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E1E1E),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFDC2626),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEE2E2),
    onSecondaryContainer = Color(0xFFDC2626),
    tertiary = Color(0xFF7C3AED),
    onTertiary = Color.White,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),
    background = Color(0xFFEEEEEE),
    onBackground = Color(0xFF1F2937),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F2937),
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF6B7280)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Bold
    ),
    headlineMedium = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Bold
    ),
    headlineSmall = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Bold
    ),
    titleSmall = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Bold
    ),
    bodyLarge = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Normal
    ),
    labelMedium = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Normal
    ),
    labelSmall = TextStyle(
        color = Color.Black,
        fontWeight = FontWeight.Normal
    )
).let { baseTypography ->
    baseTypography.copy(
        headlineLarge = baseTypography.headlineLarge.merge(TextStyle(fontSize = 32.sp)),
        headlineMedium = baseTypography.headlineMedium.merge(TextStyle(fontSize = 28.sp)),
        headlineSmall = baseTypography.headlineSmall.merge(TextStyle(fontSize = 24.sp)),
        titleLarge = baseTypography.titleLarge.merge(TextStyle(fontSize = 22.sp)),
        titleMedium = baseTypography.titleMedium.merge(TextStyle(fontSize = 18.sp)),
        titleSmall = baseTypography.titleSmall.merge(TextStyle(fontSize = 16.sp)),
        bodyLarge = baseTypography.bodyLarge.merge(TextStyle(fontSize = 16.sp)),
        bodyMedium = baseTypography.bodyMedium.merge(TextStyle(fontSize = 14.sp)),
        bodySmall = baseTypography.bodySmall.merge(TextStyle(fontSize = 12.sp)),
        labelLarge = baseTypography.labelLarge.merge(TextStyle(fontSize = 14.sp)),
        labelMedium = baseTypography.labelMedium.merge(TextStyle(fontSize = 12.sp)),
        labelSmall = baseTypography.labelSmall.merge(TextStyle(fontSize = 11.sp))
    )
}

@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = AppTypography,
        content = content
    )
}

