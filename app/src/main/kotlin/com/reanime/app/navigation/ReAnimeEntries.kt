package com.reanime.app.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.reanime.app.R
import com.reanime.core.designsystem.LocalBottomDockClearance
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.ReAnimeBackButton
import com.reanime.core.designsystem.components.ReAnimeHeading
import com.reanime.core.designsystem.components.ReAnimeNotice
import com.reanime.core.domain.model.navigation.BottomTab
import com.reanime.feature.details.presentation.AnimePreviewSheet
import com.reanime.feature.details.presentation.navigation.AnimeDetailsKey
import com.reanime.feature.details.presentation.navigation.detailsEntries
import com.reanime.feature.home.presentation.navigation.homeEntries
import com.reanime.feature.settings.presentation.navigation.bottomTabAppearance
import com.reanime.feature.settings.presentation.navigation.settingsEntries
import kotlinx.serialization.Serializable

@Serializable
internal data object SearchLanding : NavKey

@Serializable
internal data object LibraryLanding : NavKey

internal fun EntryProviderScope<NavKey>.reAnimeEntries(
    onOpenFromHome: (NavKey) -> Unit,
    onAbout: () -> Unit,
    onHome: () -> Unit,
    onBack: () -> Unit
) {
    homeEntries(
        onAnimeSelected = { id, mirror -> onOpenFromHome(AnimeDetailsKey(id, mirror.name)) },
        preview = { anime, mirror, onDismiss ->
            AnimePreviewSheet(anime, mirror, onDismiss) { onOpenFromHome(AnimeDetailsKey(anime.id, mirror.name)) }
        }
    )
    settingsEntries(onAbout)
    entry<SearchLanding> { PendingTabScreen(BottomTab.SEARCH, R.string.search_pending, onHome) }
    entry<LibraryLanding> { PendingTabScreen(BottomTab.LIBRARY, R.string.library_pending, onHome) }
    entry<About> { InfoScreen(stringResource(R.string.about_title), R.string.about_description, onBack = onBack) }
    detailsEntries(onBack) {
        InfoScreen(
            stringResource(R.string.invalid_destination),
            R.string.invalid_destination_message,
            onBack = onBack
        )
    }
}

@Composable
private fun PendingTabScreen(tab: BottomTab, message: Int, onHome: () -> Unit) {
    val appearance = bottomTabAppearance(tab)
    InfoScreen(appearance.label, message, icon = appearance.icon, onHome = onHome)
}

@Composable
private fun InfoScreen(
    title: String,
    message: Int,
    icon: Painter? = null,
    onBack: (() -> Unit)? = null,
    onHome: (() -> Unit)? = null
) {
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { contentPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(contentPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ReAnimeSpacing.screen)
                .padding(
                    top = ReAnimeSpacing.screen,
                    bottom = ReAnimeSpacing.screen + LocalBottomDockClearance.current
                ),
            verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.section)
        ) {
            if (icon != null) {
                Icon(icon, null, Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
            }
            ReAnimeHeading(title) {
                if (onBack != null) ReAnimeBackButton(stringResource(R.string.back), onBack)
            }
            ReAnimeNotice(
                stringResource(message),
                actionLabel = if (onHome != null) stringResource(R.string.browse_home) else null,
                onAction = onHome
            )
        }
    }
}
