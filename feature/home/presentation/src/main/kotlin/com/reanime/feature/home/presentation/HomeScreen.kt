package com.reanime.feature.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.reanime.core.designsystem.LocalBottomDockClearance
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.LoadingBar
import com.reanime.core.designsystem.components.LoadingMotion
import com.reanime.core.designsystem.components.LoadingRegion
import com.reanime.core.designsystem.components.LoadingSkeleton
import com.reanime.core.designsystem.components.ReAnimeHeading
import com.reanime.core.designsystem.components.ReAnimeNotice
import com.reanime.core.designsystem.components.ReAnimePanel
import com.reanime.core.designsystem.components.ReAnimeSectionHeading
import com.reanime.core.domain.model.catalogue.AnimeSummary
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.feature.home.domain.CatalogueHome
import com.reanime.feature.home.domain.CatalogueSectionKind
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun HomeRoute(
    onAnimeSelected: (String, CatalogueMirror) -> Unit,
    viewModel: HomeScreenViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(state, viewModel::onAction, onAnimeSelected)
}

@Composable
internal fun HomeScreen(
    state: HomeScreenState,
    onAction: (HomeScreenAction) -> Unit,
    onAnimeSelected: (String, CatalogueMirror) -> Unit
) {
    val catalogue = state.catalogue
    val loading = catalogue is HomeCatalogueState.Loading ||
        (catalogue as? HomeCatalogueState.Content)?.refreshing == true
    Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { contentPadding ->
        LoadingMotion(loading) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(contentPadding),
                contentPadding = PaddingValues(
                    top = ReAnimeSpacing.large,
                    bottom = ReAnimeSpacing.large + LocalBottomDockClearance.current
                ),
                verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.section)
            ) {
                item(key = "header") {
                    HomeHeader(loading) { onAction(HomeScreenAction.Refresh) }
                }
                catalogueContent(catalogue, onAction) { onAnimeSelected(it, state.mirror) }
            }
        }
    }
}

private fun LazyListScope.catalogueContent(
    catalogue: HomeCatalogueState,
    onAction: (HomeScreenAction) -> Unit,
    onAnimeSelected: (String) -> Unit
) {
    when (catalogue) {
        HomeCatalogueState.Loading -> item(key = "loading") { HomeSkeleton() }

        is HomeCatalogueState.Error -> item(key = "error") {
            CatalogueErrorCard(catalogue.reason, onRetry = { onAction(HomeScreenAction.Retry) })
        }

        is HomeCatalogueState.Content -> {
            if (catalogue.refreshing) {
                item(key = "refreshing") {
                    LoadingBar(
                        stringResource(R.string.refreshing_catalogue),
                        Modifier.fillMaxWidth().padding(horizontal = ReAnimeSpacing.screen)
                    )
                }
            }
            catalogue.refreshError?.let { error ->
                item(key = "refresh-error") {
                    CatalogueErrorCard(error, onRetry = { onAction(HomeScreenAction.Retry) })
                }
            }
            catalogueSections(catalogue.home, onAnimeSelected)
        }
    }
}

@Composable
private fun HomeHeader(loading: Boolean, onRefresh: () -> Unit) {
    ReAnimeHeading(
        stringResource(R.string.reanime_title),
        Modifier.padding(horizontal = ReAnimeSpacing.screen)
    ) {
        TextButton(onClick = onRefresh, enabled = !loading) { Text(stringResource(R.string.refresh)) }
    }
}

@Composable
private fun HomeSkeleton() {
    LoadingRegion(stringResource(R.string.loading_catalogue)) {
        Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.section)) {
            LoadingSkeleton(
                Modifier.padding(horizontal = ReAnimeSpacing.screen).fillMaxWidth().height(FeaturedMinHeight),
                shape = MaterialTheme.shapes.extraLarge
            )
            Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)) {
                LoadingSkeleton(
                    Modifier.padding(horizontal = ReAnimeSpacing.screen).width(146.dp).height(16.dp)
                )
                LazyRow(
                    userScrollEnabled = false,
                    contentPadding = PaddingValues(horizontal = ReAnimeSpacing.screen),
                    horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)
                ) {
                    items(POSTER_PLACEHOLDER_COUNT) { PosterSkeleton() }
                }
            }
        }
    }
}

@Composable
private fun PosterSkeleton() {
    Column(Modifier.width(PosterWidth), verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small)) {
        LoadingSkeleton(Modifier.fillMaxWidth().aspectRatio(POSTER_ASPECT_RATIO))
        LoadingSkeleton(Modifier.fillMaxWidth(POSTER_TITLE_PLACEHOLDER_WIDTH).height(9.dp))
        LoadingSkeleton(Modifier.fillMaxWidth(POSTER_CAPTION_PLACEHOLDER_WIDTH).height(9.dp))
    }
}

private fun LazyListScope.catalogueSections(home: CatalogueHome, onAnimeSelected: (String) -> Unit) {
    if (home.sections.isEmpty()) {
        item(key = "empty") {
            ReAnimeNotice(
                stringResource(R.string.empty_catalogue),
                Modifier.padding(horizontal = ReAnimeSpacing.screen)
            )
        }
    }
    home.sections.asSequence().flatMap { it.anime.asSequence() }.firstOrNull { it.posterUrl != null }?.let { featured ->
        item(key = "featured") { FeaturedAnime(featured) { onAnimeSelected(featured.id) } }
    }
    items(home.sections, key = { it.kind.name }) { section ->
        Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)) {
            ReAnimeSectionHeading(
                stringResource(section.kind.titleResource()),
                Modifier.padding(horizontal = ReAnimeSpacing.screen)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = ReAnimeSpacing.screen),
                horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)
            ) {
                items(section.anime, key = { it.id }) { anime -> AnimePoster(anime) { onAnimeSelected(anime.id) } }
            }
        }
    }
}

@Composable
private fun FeaturedAnime(anime: AnimeSummary, onClick: () -> Unit) {
    val label = stringResource(R.string.open_details, anime.title)
    Box(
        Modifier.padding(horizontal = ReAnimeSpacing.screen)
            .fillMaxWidth()
            .heightIn(min = FeaturedMinHeight)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(onClickLabel = label, role = Role.Button, onClick = onClick)
    ) {
        AsyncImage(
            model = anime.posterUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.matchParentSize()
        )
        Box(Modifier.matchParentSize().background(ReAnimeLayers.artworkScrim()))
        Column(
            Modifier.align(Alignment.BottomStart).padding(ReAnimeSpacing.screen),
            verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.extraSmall)
        ) {
            Text(
                stringResource(R.string.featured_anime),
                color = Color.White,
                style = MaterialTheme.typography.labelLarge
            )
            Text(anime.title, color = Color.White, style = MaterialTheme.typography.headlineSmall, maxLines = 3)
        }
    }
}

@Composable
private fun AnimePoster(anime: AnimeSummary, onClick: () -> Unit) {
    val label = stringResource(R.string.open_details, anime.title)
    Column(
        Modifier
            .width(PosterWidth)
            .clickable(onClickLabel = label, role = Role.Button, onClick = onClick)
    ) {
        ReAnimePanel {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(POSTER_ASPECT_RATIO)
            ) {
                Text(
                    text = anime.title.take(1),
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clearAndSetSemantics { }
                )
                AsyncImage(
                    model = anime.posterUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(Modifier.height(ReAnimeSpacing.small))
        Text(anime.title, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

private val PosterWidth = 112.dp
private val FeaturedMinHeight = 220.dp
private const val POSTER_ASPECT_RATIO = 2f / 3f
private const val POSTER_PLACEHOLDER_COUNT = 3
private const val POSTER_TITLE_PLACEHOLDER_WIDTH = 0.92f
private const val POSTER_CAPTION_PLACEHOLDER_WIDTH = 0.56f

private fun CatalogueSectionKind.titleResource(): Int = when (this) {
    CatalogueSectionKind.LATEST_EPISODES -> R.string.latest_episodes
    CatalogueSectionKind.NEW_ON_SITE -> R.string.new_on_site
    CatalogueSectionKind.UPCOMING -> R.string.upcoming
}
