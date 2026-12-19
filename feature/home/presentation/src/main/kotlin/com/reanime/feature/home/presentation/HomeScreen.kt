package com.reanime.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.reanime.core.designsystem.LocalBottomDockClearance
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.LoadingMotion
import com.reanime.core.designsystem.components.LoadingRegion
import com.reanime.core.designsystem.components.LoadingSkeleton
import com.reanime.core.designsystem.components.ReAnimeArtwork
import com.reanime.core.designsystem.components.ReAnimeBrandLogo
import com.reanime.core.designsystem.components.ReAnimeNotice
import com.reanime.core.designsystem.components.ReAnimePullToRefresh
import com.reanime.core.designsystem.components.ReAnimeSectionHeading
import com.reanime.core.domain.model.catalogue.AnimeSummary
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.feature.home.domain.CatalogueHome
import com.reanime.feature.home.domain.CatalogueSectionKind
import org.koin.androidx.compose.koinViewModel

@Composable
internal fun HomeRoute(
    onAnimeSelected: (String, CatalogueMirror) -> Unit,
    preview: @Composable (AnimeSummary, CatalogueMirror, () -> Unit) -> Unit,
    viewModel: HomeScreenViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var previewedAnime by remember(state.mirror) { mutableStateOf<AnimeSummary?>(null) }
    HomeScreen(state, viewModel::onAction, onAnimeSelected, onAnimePreview = { previewedAnime = it })
    previewedAnime?.let { anime -> preview(anime, state.mirror) { previewedAnime = null } }
}

@Composable
internal fun HomeScreen(
    state: HomeScreenState,
    onAction: (HomeScreenAction) -> Unit,
    onAnimeSelected: (String, CatalogueMirror) -> Unit,
    onAnimePreview: (AnimeSummary) -> Unit
) {
    val catalogue = state.catalogue
    val loading = catalogue is HomeCatalogueState.Loading
    val refreshEnabled = !loading && !state.isRefreshing
    val onRefresh = { onAction(HomeScreenAction.Refresh) }
    val listState = rememberLazyListState()
    val heroVisible = remember(listState) {
        derivedStateOf {
            val layout = listState.layoutInfo
            val hero = layout.visibleItemsInfo.firstOrNull { it.key == HOME_HERO_KEY } ?: return@derivedStateOf false
            val visiblePixels = minOf(hero.offset + hero.size, layout.viewportEndOffset) -
                maxOf(hero.offset, layout.viewportStartOffset)
            visiblePixels >= hero.size / 2 && !listState.isScrollInProgress
        }
    }
    val screenInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
    Scaffold(contentWindowInsets = screenInsets) { contentPadding ->
        ReAnimePullToRefresh(
            refreshing = state.isRefreshing,
            enabled = refreshEnabled,
            refreshLabel = stringResource(R.string.refresh),
            refreshingLabel = stringResource(R.string.refreshing_catalogue),
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize().padding(contentPadding),
            indicatorInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)
        ) {
            LoadingMotion(loading || state.isRefreshing) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        bottom = ReAnimeSpacing.large + LocalBottomDockClearance.current
                    ),
                    verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.section)
                ) {
                    catalogueContent(
                        catalogue,
                        heroVisible,
                        onAction,
                        { onAnimeSelected(it, state.mirror) },
                        onAnimePreview
                    )
                }
            }
        }
    }
}

private fun LazyListScope.catalogueContent(
    catalogue: HomeCatalogueState,
    heroVisible: State<Boolean>,
    onAction: (HomeScreenAction) -> Unit,
    onAnimeSelected: (String) -> Unit,
    onAnimePreview: (AnimeSummary) -> Unit
) {
    when (catalogue) {
        HomeCatalogueState.Loading -> item(key = "loading") { HomeSkeleton() }

        is HomeCatalogueState.Error -> {
            homeHeaderItem()
            item(key = "error") {
                CatalogueErrorCard(catalogue.reason, onRetry = { onAction(HomeScreenAction.Retry) })
            }
        }

        is HomeCatalogueState.Content -> {
            val featured = catalogue.home.sections.asSequence().flatMap { it.anime.asSequence() }
                .filter { !it.posterUrl.isNullOrBlank() }.distinctBy { it.id }.take(HOME_HERO_LIMIT).toList()
            if (featured.isNotEmpty()) {
                item(key = HOME_HERO_KEY) {
                    HomeHero(featured, heroVisible.value, catalogue.refreshing, onAnimeSelected)
                }
            } else {
                homeHeaderItem()
            }
            catalogue.refreshError?.let { error ->
                item(key = "refresh-error") {
                    CatalogueErrorCard(error, onRetry = { onAction(HomeScreenAction.Retry) })
                }
            }
            catalogueSections(catalogue.home, catalogue.refreshing, onAnimeSelected, onAnimePreview)
        }
    }
}

private fun LazyListScope.homeHeaderItem() {
    item(key = "header") {
        HomeHeader(Modifier.padding(horizontal = ReAnimeSpacing.screen).padding(top = ReAnimeSpacing.large))
    }
}

@Composable
internal fun HomeHeader(modifier: Modifier = Modifier) {
    ReAnimeBrandLogo(
        stringResource(R.string.reanime_title),
        Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)).then(modifier)
    )
}

@Composable
private fun HomeSkeleton() {
    LoadingRegion(stringResource(R.string.loading_catalogue)) {
        Column(verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.section)) {
            Box {
                val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
                LoadingSkeleton(Modifier.fillMaxWidth().height(HomeHeroHeight + topInset), shape = RectangleShape)
                HomeHeader(Modifier.padding(horizontal = ReAnimeSpacing.screen, vertical = ReAnimeSpacing.large))
            }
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
    LoadingSkeleton(Modifier.width(PosterWidth).aspectRatio(POSTER_ASPECT_RATIO), MaterialTheme.shapes.large)
}

private fun LazyListScope.catalogueSections(
    home: CatalogueHome,
    refreshing: Boolean,
    onAnimeSelected: (String) -> Unit,
    onAnimePreview: (AnimeSummary) -> Unit
) {
    if (home.sections.isEmpty()) {
        item(key = "empty") {
            ReAnimeNotice(
                stringResource(R.string.empty_catalogue),
                Modifier.padding(horizontal = ReAnimeSpacing.screen)
            )
        }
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
                items(section.anime, key = { it.id }) { anime ->
                    AnimePoster(
                        anime,
                        refreshing,
                        onClick = { onAnimeSelected(anime.id) },
                        onPreview = { onAnimePreview(anime) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimePoster(anime: AnimeSummary, refreshing: Boolean, onClick: () -> Unit, onPreview: () -> Unit) {
    ReAnimeArtwork(
        modifier = Modifier.width(PosterWidth),
        minHeight = PosterWidth / POSTER_ASPECT_RATIO,
        shape = MaterialTheme.shapes.large,
        captionPadding = ReAnimeSpacing.medium,
        onClickLabel = stringResource(R.string.open_details, anime.title),
        onClick = onClick,
        onLongClickLabel = stringResource(R.string.preview_anime, anime.title),
        onLongClick = onPreview,
        refreshing = refreshing,
        artwork = {
            Text(
                text = anime.title.take(1),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.align(Alignment.Center).clearAndSetSemantics { }
            )
            AsyncImage(
                model = anime.posterUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
    ) {
        Text(anime.title, style = MaterialTheme.typography.titleSmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

private val PosterWidth = 126.dp
private const val POSTER_ASPECT_RATIO = 2f / 3f
private const val POSTER_PLACEHOLDER_COUNT = 3

private fun CatalogueSectionKind.titleResource(): Int = when (this) {
    CatalogueSectionKind.LATEST_EPISODES -> R.string.latest_episodes
    CatalogueSectionKind.NEW_ON_SITE -> R.string.new_on_site
    CatalogueSectionKind.UPCOMING -> R.string.upcoming
}
