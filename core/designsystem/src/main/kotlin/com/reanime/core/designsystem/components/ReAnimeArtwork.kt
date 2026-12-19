package com.reanime.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing

@Composable
fun ReAnimeArtwork(
    modifier: Modifier = Modifier,
    minHeight: Dp = 0.dp,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    captionPadding: Dp = ReAnimeSpacing.screen,
    onClickLabel: String? = null,
    onClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    refreshing: Boolean = false,
    artwork: @Composable BoxScope.() -> Unit,
    caption: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = shape,
        color = colors.surfaceContainer,
        contentColor = colors.onBackground,
        border = BorderStroke(1.dp, ReAnimeLayers.outline)
    ) {
        val interaction = if (onClick != null) {
            Modifier.combinedClickable(
                onClickLabel = onClickLabel,
                role = Role.Button,
                onLongClickLabel = onLongClickLabel,
                onLongClick = onLongClick,
                onClick = onClick
            )
        } else {
            Modifier
        }
        var captionHeight by remember { mutableIntStateOf(0) }
        Box(Modifier.heightIn(min = minHeight).then(interaction), contentAlignment = Alignment.BottomStart) {
            artwork()
            if (refreshing) {
                Box(
                    Modifier.matchParentSize().background(ReAnimeLayers.refreshArtworkShade).refreshSweep(active = true)
                )
            }
            Box(Modifier.matchParentSize().artworkMatte(colors.background, captionPadding) { captionHeight })
            Column(
                Modifier.fillMaxWidth().onSizeChanged { captionHeight = it.height }.padding(captionPadding),
                verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.extraSmall),
                content = caption
            )
        }
    }
}

private fun Modifier.artworkMatte(matte: Color, padding: Dp, captionHeight: () -> Int): Modifier = drawWithCache {
    // Begin darkening high in the artwork, then reach readable contrast at the first line.
    val firstLine = (1f - (captionHeight() - padding.toPx()) / size.height.coerceAtLeast(1f)).coerceIn(0.04f, 0.94f)
    val gradient = Brush.verticalGradient(
        0f to matte.copy(alpha = 0f),
        firstLine * 0.35f to matte.copy(alpha = 0.07f),
        firstLine * 0.70f to matte.copy(alpha = 0.30f),
        firstLine to matte.copy(alpha = 0.65f),
        (firstLine + 1f) / 2f to matte.copy(alpha = 0.84f),
        1f to matte.copy(alpha = 0.94f)
    )
    onDrawBehind { drawRect(gradient) }
}
