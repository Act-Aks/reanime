package com.reanime.app.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.reanime.app.R
import com.reanime.feature.details.presentation.navigation.AnimeDetailsKey
import com.reanime.feature.details.presentation.navigation.detailsEntries
import com.reanime.feature.home.presentation.navigation.homeEntries

internal fun EntryProviderScope<NavKey>.reAnimeEntries(onOpenFromHome: (NavKey) -> Unit, onBack: () -> Unit) {
    homeEntries(
        onAbout = { onOpenFromHome(About) },
        onAnimeSelected = { id, mirror -> onOpenFromHome(AnimeDetailsKey(id, mirror.name)) }
    )
    entry<About> { InfoScreen(R.string.about_title, R.string.about_description, onBack) }
    detailsEntries(onBack) {
        InfoScreen(R.string.invalid_destination, R.string.invalid_destination_message, onBack)
    }
}

@Composable
private fun InfoScreen(title: Int, message: Int, onBack: () -> Unit) {
    Scaffold { contentPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(contentPadding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(title))
            Text(stringResource(message))
            Button(onClick = onBack) { Text(stringResource(R.string.back)) }
        }
    }
}
