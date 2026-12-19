package com.reanime.app.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.lerp
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.NavigationDock
import com.reanime.feature.settings.presentation.navigation.bottomTabAppearance

@Composable
internal fun ReAnimeBottomBar(
    tabs: List<ReAnimeTab>,
    selected: ReAnimeTab,
    compact: Boolean,
    onSelect: (ReAnimeTab) -> Unit
) {
    val expansion by animateFloatAsState(if (compact) 0f else 1f, tween(durationMillis = 240), label = "Dock size")
    Box(
        Modifier.fillMaxWidth()
            .background(ReAnimeLayers.dockScrim())
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(horizontal = ReAnimeSpacing.medium)
            .padding(
                top = ReAnimeSpacing.medium,
                bottom = lerp(ReAnimeSpacing.extraSmall, ReAnimeSpacing.small, expansion)
            ),
        contentAlignment = Alignment.Center
    ) {
        NavigationDock(tabs, selected, {
            bottomTabAppearance(it.preference)
        }, expansion = expansion, onSelect = onSelect)
    }
}
