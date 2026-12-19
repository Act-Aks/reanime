package com.reanime.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.LoadingBar
import com.reanime.core.designsystem.components.LoadingRegion
import com.reanime.core.designsystem.components.LoadingSkeleton
import com.reanime.core.designsystem.components.NavigationDock
import com.reanime.core.designsystem.components.ReAnimePanel
import com.reanime.core.designsystem.components.ReAnimeSectionHeading
import com.reanime.core.domain.model.navigation.BottomTab
import com.reanime.core.domain.model.navigation.BottomTabLayout
import com.reanime.core.domain.model.navigation.TabMove
import com.reanime.feature.settings.presentation.navigation.bottomTabAppearance

@Composable
internal fun AppearanceSettings(state: SettingsScreenState, onAction: (SettingsScreenAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)) {
        ReAnimeSectionHeading(stringResource(R.string.settings_appearance))
        AccentPicker(state) { onAction(SettingsScreenAction.SelectAccent(it)) }
        ReAnimePanel(Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(ReAnimeSpacing.large),
                verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)
            ) {
                Text(stringResource(R.string.settings_bottom_tabs), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.settings_bottom_tabs_summary),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                when {
                    state.tabDraft != null -> BottomTabEditor(state, state.tabDraft, onAction)

                    state.tabsLoading -> LoadingRegion(stringResource(R.string.settings_loading)) {
                        LoadingSkeleton(Modifier.fillMaxWidth().height(48.dp))
                    }

                    state.tabs == null -> Text(
                        stringResource(R.string.settings_tabs_read_failure),
                        color = MaterialTheme.colorScheme.error
                    )

                    else -> FilledTonalButton(
                        onClick = { onAction(SettingsScreenAction.EditTabs) },
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(stringResource(R.string.settings_edit_tabs))
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomTabEditor(
    state: SettingsScreenState,
    draft: BottomTabLayout,
    onAction: (SettingsScreenAction) -> Unit
) {
    val previewDescription = stringResource(R.string.settings_tab_preview)
    val previewOrder = draft.visible.map { bottomTabAppearance(it).label }.joinToString(", ")
    Text(previewDescription, style = MaterialTheme.typography.labelLarge)
    NavigationDock(
        items = draft.visible,
        selected = BottomTab.SETTINGS,
        appearance = { bottomTabAppearance(it) },
        modifier = Modifier.clearAndSetSemantics { contentDescription = previewOrder }
    )
    Column {
        draft.order.forEachIndexed { index, tab ->
            key(tab) {
                HorizontalDivider(color = ReAnimeLayers.outline)
                TabEditorRow(draft, tab, index, enabled = !state.tabsSaving, onAction)
            }
        }
    }
    if (state.tabsSaving) LoadingBar(stringResource(R.string.settings_tabs_saving))
    if (state.tabSaveError != null) {
        Text(stringResource(R.string.settings_tabs_save_failure), color = MaterialTheme.colorScheme.error)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small)) {
        FilledTonalButton(
            onClick = { onAction(SettingsScreenAction.SaveTabs) },
            enabled = !state.tabsSaving,
            shape = MaterialTheme.shapes.medium
        ) {
            Text(stringResource(R.string.settings_save_tabs))
        }
        TextButton(
            onClick = { onAction(SettingsScreenAction.ResetTabs) },
            enabled = !state.tabsSaving && draft != BottomTabLayout.Default,
            shape = MaterialTheme.shapes.small
        ) { Text(stringResource(R.string.settings_reset_tabs)) }
        TextButton(
            onClick = { onAction(SettingsScreenAction.CancelTabChanges) },
            enabled = !state.tabsSaving,
            shape = MaterialTheme.shapes.small
        ) {
            Text(stringResource(R.string.settings_cancel_tabs))
        }
    }
}

@Composable
private fun TabEditorRow(
    layout: BottomTabLayout,
    tab: BottomTab,
    index: Int,
    enabled: Boolean,
    onAction: (SettingsScreenAction) -> Unit
) {
    val item = bottomTabAppearance(tab)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(item.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.weight(1f).padding(horizontal = ReAnimeSpacing.small)) {
            Text(item.label, style = MaterialTheme.typography.titleSmall)
            if (!tab.canHide) {
                Text(stringResource(R.string.settings_tab_required), style = MaterialTheme.typography.labelSmall)
            }
        }
        MoveTabButton(up = true, item.label, enabled && index > 0) {
            onAction(SettingsScreenAction.MoveTab(tab, TabMove.UP))
        }
        MoveTabButton(up = false, item.label, enabled && index < layout.order.lastIndex) {
            onAction(SettingsScreenAction.MoveTab(tab, TabMove.DOWN))
        }
        if (tab.canHide) {
            val label = stringResource(R.string.settings_tab_visibility, item.label)
            Switch(
                checked = layout.isVisible(tab),
                onCheckedChange = { onAction(SettingsScreenAction.SetTabVisible(tab, it)) },
                modifier = Modifier.semantics { contentDescription = label },
                enabled = enabled
            )
        }
    }
}

@Composable
private fun MoveTabButton(up: Boolean, tab: String, enabled: Boolean, onClick: () -> Unit) {
    val label = stringResource(if (up) R.string.settings_tab_move_up else R.string.settings_tab_move_down, tab)
    IconButton(onClick = onClick, modifier = Modifier.semantics { contentDescription = label }, enabled = enabled) {
        Text(if (up) "↑" else "↓", Modifier.clearAndSetSemantics { }, style = MaterialTheme.typography.titleLarge)
    }
}
