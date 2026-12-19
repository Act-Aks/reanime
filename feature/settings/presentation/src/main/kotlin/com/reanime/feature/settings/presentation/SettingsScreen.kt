package com.reanime.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reanime.core.designsystem.LoadingBar
import com.reanime.core.designsystem.LoadingMotion
import com.reanime.core.designsystem.LoadingRegion
import com.reanime.core.designsystem.LoadingSkeleton
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun SettingsRoute(onAbout: () -> Unit, viewModel: SettingsScreenViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(state, viewModel::onAction, onAbout)
}

@Composable
private fun SettingsScreen(state: SettingsScreenState, onAction: (SettingsScreenAction) -> Unit, onAbout: () -> Unit) {
    Scaffold { insets ->
        LoadingMotion(state.loading || state.saving) {
            LazyColumn(
                Modifier.fillMaxSize().padding(insets),
                contentPadding = PaddingValues(ReAnimeSpacing.screen),
                verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.section)
            ) {
                item(key = "title") {
                    Text(
                        stringResource(R.string.settings_heading),
                        Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
                item(key = "catalogue") { CatalogueSettings(state) { onAction(SettingsScreenAction.SelectMirror(it)) } }
                item(key = "about") {
                    Card(onClick = onAbout, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(ReAnimeSpacing.large)) {
                            Text(stringResource(R.string.settings_about), style = MaterialTheme.typography.titleMedium)
                            Text(
                                stringResource(R.string.settings_about_summary),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogueSettings(state: SettingsScreenState, onSelect: (CatalogueMirror) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)) {
        Text(
            stringResource(R.string.settings_catalogue),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge
        )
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
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.selectableGroup()) {
            CatalogueMirror.entries.forEachIndexed { index, mirror ->
                if (index > 0) HorizontalDivider(Modifier.padding(horizontal = ReAnimeSpacing.large))
                val label = when (mirror) {
                    CatalogueMirror.CZ -> R.string.settings_mirror_cz
                    CatalogueMirror.BZ -> R.string.settings_mirror_bz
                    CatalogueMirror.WTF -> R.string.settings_mirror_wtf
                }
                Row(
                    Modifier.fillMaxWidth()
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
