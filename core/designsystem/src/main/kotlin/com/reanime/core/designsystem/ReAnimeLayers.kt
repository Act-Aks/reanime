package com.reanime.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

/** Extra scroll clearance above the system's own safe area when the dock overlays a screen. */
val LocalBottomDockClearance = compositionLocalOf { 0.dp }

object ReAnimeLayers {
    val panel: Color @Composable get() = MaterialTheme.colorScheme.primary.copy(alpha = 0.065f)
    val outline: Color @Composable get() = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    val selection: Color @Composable get() = MaterialTheme.colorScheme.primary.copy(alpha = 0.23f)
    val refreshArtworkShade: Color @Composable get() = MaterialTheme.colorScheme.background.copy(alpha = 0.24f)
    val previewSurface: Color @Composable get() = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f)
    val dock: Color @Composable get() = with(MaterialTheme.colorScheme) {
        lerp(surfaceContainer, primary, 0.06f).copy(alpha = 0.92f)
    }

    @Composable
    fun dockScrim(): Brush = Brush.verticalGradient(
        listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
    )
}
