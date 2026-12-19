package com.reanime.feature.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.reanime.core.designsystem.LoadingBar
import com.reanime.core.designsystem.LoadingMotion
import com.reanime.core.designsystem.LoadingRegion
import com.reanime.core.designsystem.LoadingSkeleton
import com.reanime.core.designsystem.ReAnimeSpacing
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
    Scaffold { contentPadding ->
        LoadingMotion(loading) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(contentPadding),
                contentPadding = PaddingValues(vertical = ReAnimeSpacing.large),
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
    Row(
        Modifier.fillMaxWidth().padding(horizontal = ReAnimeSpacing.screen),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small)
    ) {
        Text(
            stringResource(R.string.reanime_title),
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.headlineLarge
        )
        TextButton(onClick = onRefresh, enabled = !loading) { Text(stringResource(R.string.refresh)) }
    }
}

@Composable
private fun HomeSkeleton() {
    LoadingRegion(stringResource(R.string.loading_catalogue)) {
        Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.section)) {
            LoadingSkeleton(
                Modifier.padding(horizontal = ReAnimeSpacing.screen).fillMaxWidth().aspectRatio(FEATURED_ASPECT_RATIO),
                shape = MaterialTheme.shapes.large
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
            Text(stringResource(R.string.empty_catalogue), Modifier.padding(horizontal = ReAnimeSpacing.screen))
        }
    }
    home.sections.asSequence().flatMap { it.anime.asSequence() }.firstOrNull { it.posterUrl != null }?.let { featured ->
        item(key = "featured") { FeaturedAnime(featured) { onAnimeSelected(featured.id) } }
    }
    items(home.sections, key = { it.kind.name }) { section ->
        Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium)) {
            Text(
                text = stringResource(section.kind.titleResource()),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .padding(horizontal = ReAnimeSpacing.screen)
                    .semantics { heading() }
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
            .aspectRatio(FEATURED_ASPECT_RATIO)
            .clip(MaterialTheme.shapes.large)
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
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black))))
        Text(
            anime.title,
            Modifier.align(Alignment.BottomStart).padding(ReAnimeSpacing.large),
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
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
        Card {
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
private const val POSTER_ASPECT_RATIO = 2f / 3f
private const val FEATURED_ASPECT_RATIO = 1.95f
private const val POSTER_PLACEHOLDER_COUNT = 3
private const val POSTER_TITLE_PLACEHOLDER_WIDTH = 0.92f
private const val POSTER_CAPTION_PLACEHOLDER_WIDTH = 0.56f

private fun CatalogueSectionKind.titleResource(): Int = when (this) {
    CatalogueSectionKind.LATEST_EPISODES -> R.string.latest_episodes
    CatalogueSectionKind.NEW_ON_SITE -> R.string.new_on_site
    CatalogueSectionKind.UPCOMING -> R.string.upcoming
}
