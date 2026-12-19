package com.reanime.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reanime.core.domain.model.appearance.AppAccent

private val ReAnimeColors = darkColorScheme(
    background = Color(0xFF0D0F14),
    surface = Color(0xFF13151C),
    surfaceContainer = Color(0xFF1C1F29),
    surfaceContainerHigh = Color(0xFF262A36),
    onBackground = Color(0xFFF3F1F7),
    onSurface = Color(0xFFF3F1F7),
    onSurfaceVariant = Color(0xFFBDBACC),
    outlineVariant = Color(0xFF3D3D4A)
)

private data class AccentPalette(val primary: Color, val ink: Color, val tonal: Color)

private val AccentPalettes = mapOf(
    AppAccent.LAVENDER to AccentPalette(Color(0xFFC3AAFF), Color(0xFF241342), Color(0xFF392955)),
    AppAccent.BLUE to AccentPalette(Color(0xFF92C5FF), Color(0xFF102943), Color(0xFF1C3957)),
    AppAccent.TEAL to AccentPalette(Color(0xFF77DFCC), Color(0xFF06332C), Color(0xFF17483F)),
    AppAccent.ROSE to AccentPalette(Color(0xFFFFAFC9), Color(0xFF43192B), Color(0xFF57283A)),
    AppAccent.AMBER to AccentPalette(Color(0xFFFFCA7A), Color(0xFF3D2609), Color(0xFF503719))
)

fun AppAccent.swatchColor(): Color = AccentPalettes.getValue(this).primary

object ReAnimeSpacing {
    val extraSmall = 4.dp
    val small = 8.dp
    val medium = 12.dp
    val large = 16.dp
    val screen = 24.dp
    val section = 28.dp
}

internal fun extraLargeSculptedShape(inset: Dp = 0.dp) = SculptedCorners(34.dp - inset, 22.dp - inset)

private val ReAnimeShapes = Shapes(
    extraSmall = SculptedCorners(6.dp, 4.dp),
    small = SculptedCorners(12.dp, 8.dp),
    medium = SculptedCorners(18.dp, 12.dp),
    large = SculptedCorners(24.dp, 16.dp),
    extraLarge = extraLargeSculptedShape()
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
fun ReAnimeTheme(accent: AppAccent = AppAccent.Default, content: @Composable () -> Unit) {
    val colors = remember(accent) {
        val palette = AccentPalettes.getValue(accent)
        ReAnimeColors.copy(
            primary = palette.primary,
            onPrimary = palette.ink,
            primaryContainer = palette.tonal,
            onPrimaryContainer = palette.primary,
            inversePrimary = palette.ink,
            secondary = palette.primary,
            onSecondary = palette.ink,
            secondaryContainer = palette.tonal,
            onSecondaryContainer = palette.primary,
            tertiary = palette.primary,
            onTertiary = palette.ink,
            tertiaryContainer = palette.tonal,
            onTertiaryContainer = palette.primary,
            surfaceTint = palette.primary
        )
    }
    MaterialTheme(
        colorScheme = colors,
        typography = ReAnimeTypography,
        shapes = ReAnimeShapes,
        content = content
    )
}
