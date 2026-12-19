package com.reanime.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Extra scroll clearance above the system's own safe area when the dock overlays a screen. */
val LocalBottomDockClearance = compositionLocalOf { 0.dp }

object ReAnimeLayers {
    private const val ARTWORK_SCRIM_MIDPOINT = 0.38f

    val panel: Color @Composable get() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.055f)
    val outline: Color @Composable get() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
    val selection: Color @Composable get() = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
    val dock: Color @Composable get() = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.84f)

    fun artworkScrim(): Brush = Brush.verticalGradient(
        0f to Color.Transparent,
        ARTWORK_SCRIM_MIDPOINT to Color.Black.copy(alpha = 0.36f),
        1f to Color.Black.copy(alpha = 0.96f)
    )

    @Composable
    fun dockScrim(): Brush = Brush.verticalGradient(
        listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.96f))
    )
}
