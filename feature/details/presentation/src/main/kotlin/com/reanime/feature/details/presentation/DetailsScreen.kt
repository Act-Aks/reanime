package com.reanime.feature.details.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.LoadingMotion
import com.reanime.core.designsystem.components.LoadingRegion
import com.reanime.core.designsystem.components.LoadingSkeleton
import com.reanime.core.designsystem.components.ReAnimeArtwork
import com.reanime.core.designsystem.components.ReAnimeBackButton
import com.reanime.core.designsystem.components.ReAnimeNotice
import com.reanime.core.designsystem.components.ReAnimePanel
import com.reanime.core.designsystem.components.ReAnimePullToRefresh
import com.reanime.core.designsystem.components.ReAnimeSectionHeading
import com.reanime.core.designsystem.components.ReAnimeTag
import com.reanime.core.designsystem.components.refreshSweep
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.feature.details.domain.AnimeDetails
import com.reanime.feature.details.domain.AnimeRequest
import com.reanime.feature.details.domain.Episode
import com.reanime.feature.details.domain.EpisodeLanguage
import com.reanime.feature.details.domain.EpisodeListing
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun DetailsRoute(
    request: AnimeRequest,
    onBack: () -> Unit,
    viewModel: DetailsScreenViewModel = koinViewModel(
        key = "${request.mirror.name}:${request.animeId}"
    ) { parametersOf(request) }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val sourceLabel = when (request.mirror) {
        CatalogueMirror.CZ -> R.string.mirror_cz
        CatalogueMirror.BZ -> R.string.mirror_bz
        CatalogueMirror.WTF -> R.string.mirror_wtf
    }
    DetailsScreen(state, stringResource(sourceLabel), viewModel::onAction, onBack)
}

@Composable
internal fun DetailsScreen(
    state: DetailsScreenState,
    sourceHost: String,
    onAction: (DetailsScreenAction) -> Unit,
    onBack: () -> Unit
) {
    val onRefresh = { onAction(DetailsScreenAction.Refresh) }
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Row(
                Modifier.fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = ReAnimeSpacing.screen, vertical = ReAnimeSpacing.extraSmall),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ReAnimeBackButton(stringResource(R.string.back), onBack)
            }
        }
    ) { contentPadding ->
        ReAnimePullToRefresh(
            refreshing = state.isRefreshing,
            enabled = !state.isLoading,
            refreshLabel = stringResource(R.string.refresh),
            refreshingLabel = stringResource(R.string.refreshing_details),
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize().padding(contentPadding)
        ) {
            LoadingMotion(state.showsSkeleton || state.isRefreshing) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(ReAnimeSpacing.screen),
                    verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.large)
                ) {
                    detailsContent(state, onAction)
                    item(key = "source") { ReAnimeTag(sourceHost) }
                    item(key = "metadata-notice") { ReAnimeNotice(stringResource(R.string.metadata_notice)) }
                    episodeContent(state, onAction)
                }
            }
        }
    }
}

private fun LazyListScope.detailsContent(state: DetailsScreenState, onAction: (DetailsScreenAction) -> Unit) {
    when (val details = state.details) {
        DetailsContentState.Loading -> item(key = "details-loading") {
            LoadingRegion(stringResource(R.string.loading_details)) {
                Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)) {
                    LoadingSkeleton(Modifier.fillMaxWidth().height(HeroHeight), MaterialTheme.shapes.extraLarge)
                    LoadingSkeleton(Modifier.fillMaxWidth(TITLE_PLACEHOLDER_WIDTH).height(28.dp))
                    LoadingSkeleton(Modifier.fillMaxWidth().height(14.dp))
                    LoadingSkeleton(Modifier.fillMaxWidth(SYNOPSIS_PLACEHOLDER_WIDTH).height(14.dp))
                }
            }
        }

        is DetailsContentState.Error -> item(key = "details-error") {
            DetailsFailure(details.reason.messageResource()) { onAction(DetailsScreenAction.RetryDetails) }
        }

        is DetailsContentState.Content -> {
            details.refreshError?.let { error ->
                item(key = "details-refresh-error") {
                    DetailsFailure(error.messageResource()) { onAction(DetailsScreenAction.RetryDetails) }
                }
            }
            item(key = "details-metadata") {
                AnimeMetadata(details.data, state.synopsisExpanded, state.refreshingAll || details.refreshing, onAction)
            }
        }
    }
}

@Composable
private fun AnimeMetadata(
    details: AnimeDetails,
    expanded: Boolean,
    refreshing: Boolean,
    onAction: (DetailsScreenAction) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)) {
        DetailsHero(details, refreshing)
        if (details.genres.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small),
                verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small)
            ) {
                details.genres.forEach { ReAnimeTag(it) }
            }
        }
        details.synopsis?.let { synopsis ->
            ReAnimePanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(ReAnimeSpacing.large)) {
                    ReAnimeSectionHeading(stringResource(R.string.synopsis))
                    Text(
                        synopsis,
                        Modifier.padding(top = ReAnimeSpacing.small),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (expanded) Int.MAX_VALUE else 6,
                        overflow = TextOverflow.Ellipsis
                    )
                    TextButton(
                        onClick = { onAction(DetailsScreenAction.ToggleSynopsis) },
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(stringResource(if (expanded) R.string.show_less else R.string.show_more))
                    }
                }
            }
        }
        if (details.facts.isNotEmpty()) {
            ReAnimePanel(Modifier.fillMaxWidth()) {
                FlowRow(
                    Modifier.padding(ReAnimeSpacing.large),
                    horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.screen),
                    verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)
                ) {
                    details.facts.forEach { fact ->
                        Column {
                            Text(
                                fact.label,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(fact.value, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailsHero(details: AnimeDetails, refreshing: Boolean) {
    val poster = details.anime.posterUrl
    ReAnimeArtwork(
        modifier = Modifier.fillMaxWidth(),
        minHeight = if (poster != null) HeroHeight else 0.dp,
        refreshing = refreshing,
        artwork = {
            if (poster != null) {
                AsyncImage(
                    model = poster,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    ) {
        Text(details.anime.title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
        details.alternativeTitle?.let { Text(it, style = MaterialTheme.typography.titleSmall) }
    }
}

private fun LazyListScope.episodeContent(state: DetailsScreenState, onAction: (DetailsScreenAction) -> Unit) {
    item(key = "episode-heading") {
        ReAnimeSectionHeading(stringResource(R.string.episodes))
    }
    when (val episodes = state.episodes) {
        EpisodesContentState.Loading -> item(key = "episodes-loading") {
            LoadingRegion(stringResource(R.string.loading_episodes)) {
                Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.large)) {
                    repeat(EPISODE_PLACEHOLDER_COUNT) {
                        LoadingSkeleton(Modifier.fillMaxWidth().height(76.dp), MaterialTheme.shapes.large)
                    }
                }
            }
        }

        is EpisodesContentState.Error -> item(key = "episodes-error") {
            DetailsFailure(episodes.reason.messageResource()) { onAction(DetailsScreenAction.RetryEpisodes) }
        }

        is EpisodesContentState.Content -> {
            episodes.refreshError?.let { error ->
                item(key = "episodes-refresh-error") {
                    DetailsFailure(error.messageResource()) { onAction(DetailsScreenAction.RetryEpisodes) }
                }
            }
            if (episodes.data.isPartial) {
                item(key = "partial-listing") {
                    PartialListingNotice(episodes.data)
                }
            }
            item(key = "episode-filters") { EpisodeFilters(state.filter, onAction) }
            val visible = state.visibleEpisodes
            if (visible.isEmpty()) {
                item(key = "no-episodes") {
                    ReAnimeNotice(
                        stringResource(
                            if (episodes.data.episodes.isEmpty()) R.string.no_episodes else R.string.no_filter_matches
                        )
                    )
                }
            }
            items(visible, key = { "episode-${it.number}" }) { episode ->
                EpisodeCard(
                    episode,
                    expanded = state.selectedEpisode == episode.number,
                    refreshing = state.refreshingAll || episodes.refreshing
                ) {
                    onAction(DetailsScreenAction.SelectEpisode(episode.number))
                }
            }
        }
    }
}

@Composable
private fun PartialListingNotice(listing: EpisodeListing) {
    val total = listing.reportedCount ?: return
    ReAnimeNotice(pluralStringResource(R.plurals.partial_listing, total, listing.episodes.size, total))
}

@Composable
private fun EpisodeFilters(selected: EpisodeFilter, onAction: (DetailsScreenAction) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small)) {
        items(EpisodeFilter.entries) { filter ->
            FilterChip(
                selected = filter == selected,
                onClick = { onAction(DetailsScreenAction.FilterEpisodes(filter)) },
                shape = MaterialTheme.shapes.small,
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = filter == selected,
                    borderColor = ReAnimeLayers.outline,
                    selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                    selectedBorderWidth = 1.dp
                ),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = ReAnimeLayers.panel,
                    selectedContainerColor = ReAnimeLayers.selection,
                    selectedLabelColor = MaterialTheme.colorScheme.primary
                ),
                label = {
                    Text(
                        stringResource(
                            when (filter) {
                                EpisodeFilter.ALL -> R.string.all
                                EpisodeFilter.SUB -> R.string.sub
                                EpisodeFilter.DUB -> R.string.dub
                            }
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun EpisodeCard(episode: Episode, expanded: Boolean, refreshing: Boolean, onClick: () -> Unit) {
    val description = stringResource(if (expanded) R.string.expanded else R.string.collapsed)
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (expanded) ReAnimeLayers.selection else ReAnimeLayers.panel,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, if (expanded) MaterialTheme.colorScheme.primary else ReAnimeLayers.outline),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { stateDescription = description }
    ) {
        Column(
            Modifier.fillMaxWidth().refreshSweep(refreshing).padding(ReAnimeSpacing.large),
            verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small)
        ) {
            Text(
                stringResource(R.string.episode_title, episode.number, episode.title),
                style = MaterialTheme.typography.titleSmall
            )
            val labels = episode.languages.map { language ->
                stringResource(
                    if (language == EpisodeLanguage.SUB) R.string.sub else R.string.dub
                )
            }
            if (labels.isNotEmpty()) ReAnimeTag(stringResource(R.string.site_tags, labels.joinToString(" · ")))
            if (expanded) {
                Text(episode.synopsis ?: stringResource(R.string.no_synopsis))
                episode.aired?.let { Text(stringResource(R.string.aired, it)) }
            } else {
                Text(
                    stringResource(R.string.episode_info),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

private val HeroHeight = 284.dp
private const val TITLE_PLACEHOLDER_WIDTH = 0.74f
private const val SYNOPSIS_PLACEHOLDER_WIDTH = 0.82f
private const val EPISODE_PLACEHOLDER_COUNT = 3
