package com.reanime.feature.details.presentation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.ReAnimeBackButton
import com.reanime.core.designsystem.components.refreshSweep
import com.reanime.feature.details.domain.AnimeDetails

internal const val DETAILS_HERO_KEY = "details-hero"
internal val DetailsHeroHeight = 410.dp
internal val DetailsToolbarHeight = 56.dp
private val HeroShadeStops = listOf(0f to 0.82f, 0.30f to 0.15f, 0.49f to 0.48f, 0.67f to 0.80f, 1f to 1f)

@Composable
internal fun DetailsHero(details: AnimeDetails, refreshing: Boolean) {
    val colors = MaterialTheme.colorScheme
    val poster = details.anime.posterUrl
    Box(
        Modifier.fillMaxWidth().background(colors.background),
        contentAlignment = Alignment.BottomStart
    ) {
        if (poster != null) {
            AsyncImage(
                model = poster,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.matchParentSize()
            )
            if (refreshing) {
                Box(
                    Modifier.matchParentSize().background(ReAnimeLayers.refreshArtworkShade).refreshSweep(active = true)
                )
            }
            val shade = remember(colors.background) {
                val stops = HeroShadeStops.map { (stop, alpha) -> stop to colors.background.copy(alpha = alpha) }
                Brush.verticalGradient(*stops.toTypedArray())
            }
            Box(Modifier.matchParentSize().background(shade))
        }
        Column(
            Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                .heightIn(min = if (poster == null) DetailsToolbarHeight else DetailsHeroHeight)
                .padding(top = DetailsToolbarHeight + ReAnimeSpacing.medium, bottom = ReAnimeSpacing.large)
                .padding(horizontal = ReAnimeSpacing.screen),
            verticalArrangement = Arrangement.spacedBy(ReAnimeSpacing.small, Alignment.Bottom)
        ) {
            Text(
                details.anime.title,
                Modifier.semantics { heading() },
                color = colors.onBackground,
                style = MaterialTheme.typography.headlineMedium
            )
            details.alternativeTitle?.let {
                Text(it, color = colors.onBackground, style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
internal fun DetailsToolbar(title: String?, reveal: State<Float>, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val motion = rememberCoroutineScope().coroutineContext[MotionDurationScale]
    val progress = remember(title, reveal, motion) {
        derivedStateOf {
            val fraction = if (title != null) reveal.value else 0f
            if (motion?.scaleFactor == 0f) {
                if (fraction >= 1f) 1f else 0f
            } else {
                FastOutSlowInEasing.transform(fraction)
            }
        }
    }
    val showTitle by remember(progress) { derivedStateOf { progress.value >= 1f } }
    val colors = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().drawBehind { drawRect(colors.surface.copy(alpha = progress.value)) }
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .heightIn(min = DetailsToolbarHeight)
            .padding(horizontal = ReAnimeSpacing.screen, vertical = ReAnimeSpacing.extraSmall),
        horizontalArrangement = Arrangement.spacedBy(ReAnimeSpacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ReAnimeBackButton(
            stringResource(R.string.back),
            onBack,
            Modifier.shadow(6.dp, MaterialTheme.shapes.medium, clip = false)
        )
        if (title != null) {
            Text(
                title,
                Modifier.weight(1f).graphicsLayer {
                    alpha = progress.value
                    translationY = 10.dp.toPx() * (1f - progress.value)
                }.semantics {
                    if (showTitle) heading() else hideFromAccessibility()
                },
                color = colors.onSurface,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
