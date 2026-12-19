package com.reanime.feature.home.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import coil3.compose.AsyncImage
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.refreshSweep
import com.reanime.core.domain.model.catalogue.AnimeSummary
import kotlinx.coroutines.delay

internal val HomeHeroHeight = 440.dp
internal const val HOME_HERO_KEY = "featured"
internal const val HOME_HERO_LIMIT = 5
private const val AUTO_ADVANCE_MILLIS = 5500L
private val HeroShadeStops = listOf(
    0f to 0.84f,
    0.15f to 0.68f,
    0.34f to 0.12f,
    0.51f to 0.42f,
    0.67f to 0.8f,
    0.86f to 0.96f,
    1f to 1f
)

@Composable
internal fun HomeHero(titles: List<AnimeSummary>, visible: Boolean, refreshing: Boolean, onSelect: (String) -> Unit) {
    key(titles.map { it.id }) {
        val looping = titles.size > 1
        // Begin at a multiple of the real title count so both ends can wrap without a reset.
        val midpoint = Int.MAX_VALUE / 2
        val start = if (looping) midpoint - midpoint % titles.size else 0
        val pager = rememberPagerState(initialPage = start) { if (looping) Int.MAX_VALUE else 1 }
        val selected = pager.settledPage % titles.size
        val buttonInteraction = remember { MutableInteractionSource() }
        val pressing by buttonInteraction.collectIsPressedAsState()
        val firstPage by remember(pager) {
            derivedStateOf {
                val page = pager.currentPage
                if (pager.currentPageOffsetFraction < 0f && page > 0) page - 1 else page
            }
        }
        val pages = firstPage..minOf(firstPage + 1, pager.pageCount - 1)
        AutoAdvanceHero(pager, looping && visible && !refreshing && !pressing, titles.size, start)
        val topInset = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
        Box(Modifier.fillMaxWidth().heightIn(min = HomeHeroHeight + topInset), propagateMinConstraints = true) {
            HeroBackdrop(titles, pages, pager, refreshing, Modifier.matchParentSize())
            HorizontalPager(
                state = pager,
                modifier = Modifier.matchParentSize(),
                userScrollEnabled = looping
            ) { Box(Modifier.fillMaxSize()) }
            HeroOverlay(
                titles,
                pages,
                pager,
                selected,
                buttonInteraction,
                onSelect
            )
        }
    }
}

@Composable
private fun AutoAdvanceHero(pager: PagerState, active: Boolean, titleCount: Int, start: Int) {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val focused = LocalWindowInfo.current.isWindowFocused
    val dragging by pager.interactionSource.collectIsDraggedAsState()
    val interval = LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(
        AUTO_ADVANCE_MILLIS,
        containsText = true,
        containsControls = true
    ) ?: AUTO_ADVANCE_MILLIS
    val running = active && focused && !dragging && lifecycleState == Lifecycle.State.RESUMED
    LaunchedEffect(pager, running, pager.settledPage, interval) {
        if (!running) return@LaunchedEffect
        while (true) {
            delay(interval)
            if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f || pager.isScrollInProgress) continue
            val page = pager.currentPage
            if (page == pager.pageCount - 1) pager.scrollToPage(start + page % titleCount)
            pager.animateScrollToPage(pager.currentPage + 1)
        }
    }
}

@Composable
private fun HeroBackdrop(
    titles: List<AnimeSummary>,
    pages: IntRange,
    pager: PagerState,
    refreshing: Boolean,
    modifier: Modifier
) {
    val background = MaterialTheme.colorScheme.background
    val shade = remember(background) {
        val stops = HeroShadeStops.map { (stop, alpha) -> stop to background.copy(alpha = alpha) }
        Brush.verticalGradient(*stops.toTypedArray())
    }
    Box(modifier.background(background)) {
        for (page in pages) {
            key(page) {
                AsyncImage(
                    model = titles[page % titles.size].posterUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.matchParentSize().graphicsLayer {
                        // Blend the next image over an opaque base, avoiding a dark flash mid-swipe.
                        alpha = if (page == pages.first) 1f else pager.blendFor(page)
                    }
                )
            }
        }
        if (refreshing) {
            Box(Modifier.matchParentSize().background(ReAnimeLayers.refreshArtworkShade).refreshSweep(active = true))
        }
        Box(Modifier.matchParentSize().background(shade))
    }
}

@Composable
private fun HeroOverlay(
    titles: List<AnimeSummary>,
    pages: IntRange,
    pager: PagerState,
    selected: Int,
    buttonInteraction: MutableInteractionSource,
    onSelect: (String) -> Unit
) {
    val foreground = MaterialTheme.colorScheme.onBackground
    Column(
        Modifier.fillMaxWidth().padding(horizontal = ReAnimeSpacing.screen)
            .padding(top = ReAnimeSpacing.large, bottom = ReAnimeSpacing.section),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        HomeHeader()
        Column(
            Modifier.padding(top = ReAnimeSpacing.screen),
            verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small)
        ) {
            Text(
                stringResource(R.string.featured_anime),
                color = foreground,
                style = MaterialTheme.typography.labelLarge
            )
            HeroTitles(titles, pages, pager, selected)
            Button(
                onClick = { onSelect(titles[pager.settledPage % titles.size].id) },
                shape = MaterialTheme.shapes.medium,
                interactionSource = buttonInteraction
            ) { Text(stringResource(R.string.explore_anime)) }
            if (titles.size > 1) {
                Spacer(Modifier.height(ReAnimeSpacing.extraSmall))
                HeroDots(titles.size, pages, pager, Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}

@Composable
private fun HeroTitles(titles: List<AnimeSummary>, pages: IntRange, pager: PagerState, selected: Int) {
    val position = stringResource(R.string.featured_position, selected + 1, titles.size)
    Box(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            heading()
            if (titles.size > 1) stateDescription = position
        }
    ) {
        for (page in pages) {
            val index = page % titles.size
            Text(
                titles[index].title,
                Modifier.graphicsLayer { alpha = (pager.blendFor(page) * 2f - 1f).coerceAtLeast(0f) }
                    .semantics { if (index != selected) hideFromAccessibility() },
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun PagerState.blendFor(page: Int): Float =
    (1f - kotlin.math.abs(getOffsetDistanceInPages(page))).coerceIn(0f, 1f)

@Composable
private fun HeroDots(count: Int, pages: IntRange, pager: PagerState, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val slotWidth = 18.dp
    Canvas(modifier.size(slotWidth * count + ReAnimeSpacing.small * (count - 1), 6.dp)) {
        val diameter = size.height
        val slot = slotWidth.toPx()
        val step = slot + ReAnimeSpacing.small.toPx()
        val first = pages.first
        val second = pages.last
        val firstWeight = pager.blendFor(first)
        val secondWeight = pager.blendFor(second)
        val inactive = colors.onBackground.copy(alpha = 0.42f)
        repeat(count) { index ->
            val weight = when (index) {
                first % count -> firstWeight
                second % count -> secondWeight
                else -> 0f
            }
            val visualIndex = if (layoutDirection == LayoutDirection.Rtl) count - 1 - index else index
            val width = diameter + (slot - diameter) * weight
            drawRoundRect(
                color = lerp(inactive, colors.primary, weight),
                topLeft = Offset(visualIndex * step + (slot - width) / 2, 0f),
                size = Size(width, diameter),
                cornerRadius = CornerRadius(diameter / 2)
            )
        }
    }
}
