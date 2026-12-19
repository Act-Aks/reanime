package com.reanime.app.navigation

import androidx.navigation3.runtime.NavKey
import com.reanime.core.domain.model.navigation.BottomTab
import com.reanime.feature.home.presentation.navigation.HomeKey
import com.reanime.feature.settings.presentation.navigation.SettingsKey

// Keep this enum as the saved navigation identity for existing tab and stack state.
internal enum class ReAnimeTab(val preference: BottomTab, val root: NavKey) {
    HOME(BottomTab.HOME, HomeKey),
    SEARCH(BottomTab.SEARCH, SearchLanding),
    LIBRARY(BottomTab.LIBRARY, LibraryLanding),
    SETTINGS(BottomTab.SETTINGS, SettingsKey)
}
