package com.reanime.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.reanime.core.designsystem.R
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing

@Composable
fun ReAnimeBrandLogo(label: String, modifier: Modifier = Modifier) {
    Image(
        painterResource(R.drawable.ic_reanime),
        contentDescription = label,
        modifier = modifier.size(44.dp).clip(MaterialTheme.shapes.medium).semantics { heading() }
    )
}

@Composable
fun ReAnimePanel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        color = ReAnimeLayers.panel,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, ReAnimeLayers.outline),
        content = content
    )
}

@Composable
fun ReAnimeHeading(title: String, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.headlineLarge
        )
        actions()
    }
}

@Composable
fun ReAnimeSectionHeading(title: String, modifier: Modifier = Modifier) {
    Text(title, modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
}

@Composable
fun ReAnimeTag(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = ReAnimeLayers.panel,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        border = BorderStroke(1.dp, ReAnimeLayers.outline)
    ) {
        Text(
            label,
            Modifier.padding(horizontal = ReAnimeSpacing.medium, vertical = ReAnimeSpacing.extraSmall),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
fun ReAnimeNotice(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    ReAnimePanel(modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(ReAnimeSpacing.large),
            verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)
        ) {
            Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (actionLabel != null && onAction != null) {
                FilledTonalButton(onClick = onAction, shape = MaterialTheme.shapes.medium) { Text(actionLabel) }
            }
        }
    }
}
