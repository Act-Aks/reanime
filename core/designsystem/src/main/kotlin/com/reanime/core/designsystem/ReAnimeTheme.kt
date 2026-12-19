package com.reanime.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val ReAnimeColors = darkColorScheme(
    primary = Color(0xFFC3AAFF),
    onPrimary = Color(0xFF241342),
    primaryContainer = Color(0xFF33274D),
    onPrimaryContainer = Color(0xFFE5D8FF),
    background = Color(0xFF0D0F14),
    surface = Color(0xFF13151C),
    surfaceContainer = Color(0xFF1C1F29),
    surfaceContainerHigh = Color(0xFF262A36),
    onBackground = Color(0xFFF3F1F7),
    onSurface = Color(0xFFF3F1F7),
    onSurfaceVariant = Color(0xFFBDBACC),
    outlineVariant = Color(0xFF3D3D4A)
)

object ReAnimeSpacing {
    val extraSmall = 4.dp
    val small = 8.dp
    val medium = 12.dp
    val large = 16.dp
    val screen = 24.dp
    val section = 28.dp
}

private val ReAnimeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private val ReAnimeTypography = Typography().run {
    copy(
        headlineLarge = headlineLarge.copy(fontWeight = FontWeight.Bold),
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold)
    )
}

@Composable
fun ReAnimeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ReAnimeColors,
        typography = ReAnimeTypography,
        shapes = ReAnimeShapes,
        content = content
    )
}
