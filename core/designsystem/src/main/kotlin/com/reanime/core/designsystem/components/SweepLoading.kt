package com.reanime.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.unit.dp
import com.reanime.core.designsystem.ReAnimeLayers
import kotlin.math.abs

private const val SWEEP_DURATION_MILLIS = 1350
private const val SWEEP_PAUSE_MILLIS = 250
private const val COLUMN_COUNT = 5
private const val WAVE_RADIUS_IN_COLUMNS = 2.4f
private const val PEAK_OPACITY = 0.32f
private const val SEAM_WIDTH_FRACTION = 0.06f
private val MaxColumnSeam = 1.dp
private val LocalSweepPhase = compositionLocalOf<State<Float>?> { null }

/** A single clock for all loading surfaces on a screen; its phase is read during drawing. */
@Composable
fun LoadingMotion(active: Boolean, content: @Composable () -> Unit) {
    val phase = if (active) {
        rememberInfiniteTransition(label = "ReAnime loading").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(SWEEP_DURATION_MILLIS, SWEEP_PAUSE_MILLIS, LinearEasing)),
            label = "Loading wave"
        )
    } else {
        null
    }
    // Both endpoints leave every column unlit, including when system duration scale is zero.
    CompositionLocalProvider(LocalSweepPhase provides phase, content = content)
}

/** Visible to accessibility as a single indeterminate progress indicator. */
@Composable
fun LoadingRegion(label: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier.clearAndSetSemantics {
            contentDescription = label
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        }
    ) { content() }
}

@Composable
fun LoadingSkeleton(modifier: Modifier = Modifier, shape: Shape = MaterialTheme.shapes.medium) {
    val base = ReAnimeLayers.panel
    Box(modifier.clip(shape).background(base).loadingSweep(PEAK_OPACITY))
}

@Composable
fun Modifier.refreshSweep(active: Boolean): Modifier = if (active) loadingSweep(REFRESH_PEAK_OPACITY) else this

@Composable
private fun Modifier.loadingSweep(peakOpacity: Float): Modifier {
    val phase = LocalSweepPhase.current ?: return this
    val highlight = MaterialTheme.colorScheme.primary
    return drawWithCache {
        val columnWidth = size.width / COLUMN_COUNT
        val seam = minOf(MaxColumnSeam.toPx(), columnWidth * SEAM_WIDTH_FRACTION)
        val waveTravel = (COLUMN_COUNT - 1) + 2f * WAVE_RADIUS_IN_COLUMNS
        onDrawBehind {
            val progress = phase.value
            if (progress > 0f && progress < 1f) {
                val crest = progress * waveTravel - WAVE_RADIUS_IN_COLUMNS
                repeat(COLUMN_COUNT) { column ->
                    val proximity = (1f - abs(column - crest) / WAVE_RADIUS_IN_COLUMNS).coerceAtLeast(0f)
                    // The crest is continuous, but only each column's opacity changes.
                    val opacity = peakOpacity * proximity * proximity
                    val width = if (column == COLUMN_COUNT - 1) columnWidth else columnWidth - seam
                    drawRect(
                        color = highlight.copy(alpha = opacity),
                        topLeft = Offset(column * columnWidth, 0f),
                        size = Size(width, size.height)
                    )
                }
            }
        }
    }
}

private const val REFRESH_PEAK_OPACITY = 0.28f

@Composable
fun LoadingBar(label: String, modifier: Modifier = Modifier) {
    LoadingRegion(label, modifier) {
        LoadingSkeleton(Modifier.fillMaxWidth().height(6.dp), MaterialTheme.shapes.small)
    }
}
