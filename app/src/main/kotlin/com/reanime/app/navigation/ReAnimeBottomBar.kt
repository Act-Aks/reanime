package com.reanime.app.navigation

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.reanime.core.designsystem.ReAnimeLayers
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.NavigationDock
import com.reanime.feature.settings.presentation.navigation.bottomTabAppearance

@Composable
internal fun ReAnimeBottomBar(tabs: List<ReAnimeTab>, selected: ReAnimeTab, onSelect: (ReAnimeTab) -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .background(ReAnimeLayers.dockScrim())
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(horizontal = ReAnimeSpacing.medium)
            .padding(top = ReAnimeSpacing.medium, bottom = ReAnimeSpacing.small),
        contentAlignment = Alignment.Center
    ) {
        NavigationDock(tabs, selected, { bottomTabAppearance(it.preference) }, onSelect = onSelect)
    }
}
