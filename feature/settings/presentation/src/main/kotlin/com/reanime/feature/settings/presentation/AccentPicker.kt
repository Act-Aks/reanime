package com.reanime.feature.settings.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.LoadingBar
import com.reanime.core.designsystem.components.LoadingRegion
import com.reanime.core.designsystem.components.LoadingSkeleton
import com.reanime.core.designsystem.components.ReAnimePanel
import com.reanime.core.designsystem.swatchColor
import com.reanime.core.domain.model.appearance.AppAccent

@Composable
internal fun AccentPicker(state: SettingsScreenState, onSelect: (AppAccent) -> Unit) {
    ReAnimePanel(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(ReAnimeSpacing.large),
            verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)
        ) {
            Text(stringResource(R.string.settings_accent), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.settings_accent_summary),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            when {
                state.accentLoading -> LoadingRegion(stringResource(R.string.settings_loading)) {
                    LoadingSkeleton(Modifier.fillMaxWidth().height(48.dp))
                }

                state.accent == null -> Text(
                    stringResource(R.string.settings_accent_read_failure),
                    color = MaterialTheme.colorScheme.error
                )

                else -> FlowRow(
                    Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small),
                    verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small)
                ) {
                    AppAccent.entries.forEach { accent ->
                        AccentOption(accent, state.accent == accent, enabled = !state.accentSaving) { onSelect(accent) }
                    }
                }
            }
            if (state.accentSaving) LoadingBar(stringResource(R.string.settings_accent_saving), Modifier.fillMaxWidth())
            if (state.accentSaveError != null) {
                Text(stringResource(R.string.settings_accent_save_failure), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun AccentOption(accent: AppAccent, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val swatch = accent.swatchColor()
    val label = when (accent) {
        AppAccent.LAVENDER -> R.string.settings_accent_lavender
        AppAccent.BLUE -> R.string.settings_accent_blue
        AppAccent.TEAL -> R.string.settings_accent_teal
        AppAccent.ROSE -> R.string.settings_accent_rose
        AppAccent.AMBER -> R.string.settings_accent_amber
    }
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.primaryContainer else colors.surfaceContainer,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        border = if (selected) BorderStroke(2.dp, swatch) else BorderStroke(1.dp, ReAnimeLayers.outline)
    ) {
        Row(
            Modifier.heightIn(min = 48.dp)
                .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
                .padding(horizontal = ReAnimeSpacing.medium, vertical = ReAnimeSpacing.small),
            horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(16.dp).background(swatch, CircleShape))
            Text(stringResource(label), style = MaterialTheme.typography.labelLarge)
        }
    }
}
