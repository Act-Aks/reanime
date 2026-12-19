package com.reanime.app.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.reanime.app.R
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.feature.details.presentation.navigation.AnimeDetailsKey
import com.reanime.feature.details.presentation.navigation.detailsEntries
import com.reanime.feature.home.presentation.navigation.homeEntries
import com.reanime.feature.settings.presentation.navigation.settingsEntries
import kotlinx.serialization.Serializable

@Serializable
internal data object SearchLanding : NavKey

@Serializable
internal data object LibraryLanding : NavKey

internal fun EntryProviderScope<NavKey>.reAnimeEntries(
    onOpenFromHome: (NavKey) -> Unit,
    onAbout: () -> Unit,
    onBack: () -> Unit
) {
    homeEntries { id, mirror -> onOpenFromHome(AnimeDetailsKey(id, mirror.name)) }
    settingsEntries(onAbout)
    entry<SearchLanding> { InfoScreen(R.string.tab_search, R.string.search_pending) }
    entry<LibraryLanding> { InfoScreen(R.string.tab_library, R.string.library_pending) }
    entry<About> { InfoScreen(R.string.about_title, R.string.about_description, onBack) }
    detailsEntries(onBack) {
        InfoScreen(R.string.invalid_destination, R.string.invalid_destination_message, onBack)
    }
}

@Composable
private fun InfoScreen(title: Int, message: Int, onBack: (() -> Unit)? = null) {
    Scaffold { contentPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(contentPadding)
                .verticalScroll(rememberScrollState()).padding(ReAnimeSpacing.screen),
            verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.large)
        ) {
            Text(
                stringResource(title),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineLarge
            )
            Text(stringResource(message), color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (onBack != null) Button(onClick = onBack) { Text(stringResource(R.string.back)) }
        }
    }
}
