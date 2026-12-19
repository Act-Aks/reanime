package com.reanime.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun <T> NavigationDock(
    items: List<T>,
    selected: T,
    appearance: @Composable (T) -> NavigationDockItem,
    modifier: Modifier = Modifier,
    expansion: Float = 1f,
    onSelect: ((T) -> Unit)? = null
) {
    if (items.isEmpty()) return
    val targetIndex = items.indexOf(selected).coerceAtLeast(0)
    val position by animateFloatAsState(
        targetIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.79f, stiffness = 430f),
        label = "Dock selection position"
    )
    val selection = ReAnimeLayers.selection
    Surface(
        modifier = modifier.widthIn(max = lerp(320.dp, 420.dp, expansion))
            .fillMaxWidth(COMPACT_WIDTH_FRACTION + (1f - COMPACT_WIDTH_FRACTION) * expansion),
        shape = MaterialTheme.shapes.extraLarge,
        color = ReAnimeLayers.dock,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, ReAnimeLayers.outline)
    ) {
        Row(
            Modifier.selectableGroup().padding(ReAnimeSpacing.extraSmall).height(IntrinsicSize.Min)
                .drawBehind {
                    val slotWidth = size.width / items.size
                    val index = position.coerceIn(0f, items.lastIndex.toFloat())
                    val visualIndex = if (layoutDirection == LayoutDirection.Rtl) items.lastIndex - index else index
                    val stretch = abs(targetIndex - index).coerceAtMost(1f) * slotWidth * SELECTION_STRETCH
                    val left = (visualIndex * slotWidth - stretch / 2f).coerceAtLeast(0f)
                    val right = ((visualIndex + 1f) * slotWidth + stretch / 2f).coerceAtMost(size.width)
                    drawRoundRect(
                        selection,
                        topLeft = Offset(left, 0f),
                        size = Size(right - left, size.height),
                        cornerRadius = CornerRadius(20.dp.toPx())
                    )
                }
        ) {
            items.forEachIndexed { index, item ->
                key(item) {
                    DockTab(
                        item = appearance(item),
                        selected = selected == item,
                        emphasis = 1f - abs(position - index).coerceAtMost(1f),
                        expansion = expansion,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = onSelect?.let { { it(item) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun DockTab(
    item: NavigationDockItem,
    selected: Boolean,
    emphasis: Float,
    expansion: Float,
    modifier: Modifier,
    onClick: (() -> Unit)?
) {
    val interaction = if (onClick != null) {
        Modifier.selectable(selected, role = Role.Tab, onClick = onClick)
            .clearAndSetSemantics { contentDescription = item.label }
    } else {
        Modifier
    }
    val colors = MaterialTheme.colorScheme
    val foreground = lerp(colors.onSurfaceVariant, colors.primary, emphasis)
    Column(
        modifier.heightIn(min = lerp(48.dp, 56.dp, expansion))
            .clip(RoundedCornerShape(20.dp))
            .then(interaction)
            .padding(horizontal = 2.dp, vertical = ReAnimeSpacing.small),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            item.icon,
            contentDescription = null,
            tint = foreground,
            modifier = Modifier.size(lerp(22.dp, 20.dp, expansion))
        )
        Text(
            item.label,
            Modifier.clipToBounds().layout { measurable, constraints ->
                val label = measurable.measure(constraints.copy(minHeight = 0))
                val spacing = ReAnimeSpacing.extraSmall.roundToPx()
                layout(label.width, ((label.height + spacing) * expansion).roundToInt()) {
                    label.placeRelative(0, spacing)
                }
            }.alpha(expansion),
            color = foreground,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center
        )
    }
}

private const val COMPACT_WIDTH_FRACTION = 0.84f
private const val SELECTION_STRETCH = 0.18f
