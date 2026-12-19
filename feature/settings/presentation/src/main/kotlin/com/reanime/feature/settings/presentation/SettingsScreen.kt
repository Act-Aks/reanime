package com.reanime.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reanime.core.designsystem.LocalBottomDockClearance
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.LoadingBar
import com.reanime.core.designsystem.components.LoadingMotion
import com.reanime.core.designsystem.components.LoadingRegion
import com.reanime.core.designsystem.components.LoadingSkeleton
import com.reanime.core.designsystem.components.ReAnimeHeading
import com.reanime.core.designsystem.components.ReAnimePanel
import com.reanime.core.designsystem.components.ReAnimeSectionHeading
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun SettingsRoute(onAbout: () -> Unit, viewModel: SettingsScreenViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(state, viewModel::onAction, onAbout)
}

@Composable
private fun SettingsScreen(state: SettingsScreenState, onAction: (SettingsScreenAction) -> Unit, onAbout: () -> Unit) {
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { insets ->
        LoadingMotion(
            state.loading || state.saving || state.tabsLoading || state.tabsSaving ||
                state.accentLoading || state.accentSaving
        ) {
            LazyColumn(
                Modifier.fillMaxSize().padding(insets),
                contentPadding = PaddingValues(
                    start = ReAnimeSpacing.screen,
                    top = ReAnimeSpacing.screen,
                    end = ReAnimeSpacing.screen,
                    bottom = ReAnimeSpacing.screen + LocalBottomDockClearance.current
                ),
                verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.section)
            ) {
                item(key = "title") {
                    ReAnimeHeading(stringResource(R.string.settings_heading))
                }
                item(key = "appearance") { AppearanceSettings(state, onAction) }
                item(key = "catalogue") { CatalogueSettings(state) { onAction(SettingsScreenAction.SelectMirror(it)) } }
                item(key = "about") { AboutSettings(onAbout) }
            }
        }
    }
}

@Composable
private fun AboutSettings(onAbout: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)) {
        ReAnimeSectionHeading(stringResource(R.string.settings_about_section))
        ReAnimePanel(Modifier.fillMaxWidth()) {
            Column(
                Modifier.padding(ReAnimeSpacing.large),
                verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)
            ) {
                Text(
                    stringResource(R.string.settings_about_summary),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilledTonalButton(onClick = onAbout, shape = MaterialTheme.shapes.medium) {
                    Text(stringResource(R.string.settings_about))
                }
            }
        }
    }
}

@Composable
private fun CatalogueSettings(state: SettingsScreenState, onSelect: (CatalogueMirror) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)) {
        ReAnimeSectionHeading(stringResource(R.string.settings_catalogue))
        Text(stringResource(R.string.settings_mirror_description), color = MaterialTheme.colorScheme.onSurfaceVariant)
        when {
            state.loading -> LoadingRegion(stringResource(R.string.settings_loading)) {
                LoadingSkeleton(Modifier.fillMaxWidth().height(156.dp))
            }

            state.mirror == null -> Text(
                stringResource(R.string.settings_read_failure),
                color = MaterialTheme.colorScheme.error
            )

            else -> MirrorOptions(state.mirror, enabled = !state.saving, onSelect = onSelect)
        }
        if (state.saving) LoadingBar(stringResource(R.string.settings_saving), Modifier.fillMaxWidth())
        if (state.saveError != null) {
            Text(stringResource(R.string.settings_save_failure), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun MirrorOptions(selected: CatalogueMirror, enabled: Boolean, onSelect: (CatalogueMirror) -> Unit) {
    ReAnimePanel(Modifier.fillMaxWidth()) {
        Column(Modifier.selectableGroup()) {
            CatalogueMirror.entries.forEachIndexed { index, mirror ->
                if (index > 0) {
                    HorizontalDivider(
                        Modifier.padding(horizontal = ReAnimeSpacing.large),
                        color = ReAnimeLayers.outline
                    )
                }
                val label = when (mirror) {
                    CatalogueMirror.CZ -> R.string.settings_mirror_cz
                    CatalogueMirror.BZ -> R.string.settings_mirror_bz
                    CatalogueMirror.WTF -> R.string.settings_mirror_wtf
                }
                Row(
                    Modifier.fillMaxWidth()
                        .background(if (selected == mirror) ReAnimeLayers.selection else Color.Transparent)
                        .selectable(selected == mirror, enabled = enabled, role = Role.RadioButton) { onSelect(mirror) }
                        .padding(ReAnimeSpacing.large),
                    horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected == mirror, onClick = null, enabled = enabled)
                    Text(stringResource(label), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
