package com.reanime.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing

@Composable
fun <T> NavigationDock(
    items: List<T>,
    selected: T,
    appearance: @Composable (T) -> NavigationDockItem,
    modifier: Modifier = Modifier,
    onSelect: ((T) -> Unit)? = null
) {
    Surface(
        modifier = modifier.widthIn(max = 420.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = ReAnimeLayers.dock,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, ReAnimeLayers.outline)
    ) {
        Row(Modifier.selectableGroup().padding(ReAnimeSpacing.extraSmall).height(IntrinsicSize.Min)) {
            items.forEach { item ->
                key(item) {
                    DockTab(
                        item = appearance(item),
                        selected = selected == item,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = onSelect?.let { { it(item) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun DockTab(item: NavigationDockItem, selected: Boolean, modifier: Modifier, onClick: (() -> Unit)?) {
    val emphasis by animateFloatAsState(if (selected) 1f else 0f, label = "Dock selection")
    val selection = ReAnimeLayers.selection
    val interaction = if (onClick !=
        null
    ) {
        Modifier.selectable(selected, role = Role.Tab, onClick = onClick)
    } else {
        Modifier
    }
    val foreground = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier.heightIn(min = 56.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(selection.copy(alpha = selection.alpha * emphasis))
            .then(interaction)
            .padding(horizontal = 2.dp, vertical = ReAnimeSpacing.small),
        verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.extraSmall, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(item.icon, contentDescription = null, tint = foreground, modifier = Modifier.size(20.dp))
        Text(item.label, color = foreground, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
    }
}
