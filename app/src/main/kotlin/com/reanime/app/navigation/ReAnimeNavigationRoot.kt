package com.reanime.app.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.reanime.feature.home.presentation.navigation.HomeKey
import com.reanime.feature.settings.presentation.navigation.SettingsKey

@Composable
internal fun ReAnimeNavigationRoot() {
    var selectedTab by rememberSaveable { mutableStateOf(ReAnimeTab.HOME) }
    val stacks = ReAnimeTab.entries.associateWith { tab ->
        key(tab) { rememberNavBackStack(appSavedStateConfiguration, tab.root) }
    }
    val homeStack = stacks.getValue(ReAnimeTab.HOME)
    val settingsStack = stacks.getValue(ReAnimeTab.SETTINGS)
    val onBack: () -> Unit = {
        val activeStack = stacks.getValue(selectedTab)
        if (activeStack.size > 1) activeStack.popDestination() else selectedTab = ReAnimeTab.HOME
    }
    val provider = remember(homeStack, settingsStack) {
        entryProvider {
            reAnimeEntries(
                onOpenFromHome = homeStack::openFromHome,
                onAbout = { if (settingsStack.lastOrNull() == SettingsKey) settingsStack.add(About) },
                onBack = onBack
            )
        }
    }
    val decorated = stacks.mapValues { (tab, stack) ->
        key(tab) {
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator()
                ),
                entryProvider = provider
            )
        }
    }
    // Keep Home behind the active tab so predictive back can reveal it from a tab root.
    val homeEntries = decorated.getValue(ReAnimeTab.HOME)
    val entries = if (selectedTab == ReAnimeTab.HOME) homeEntries else homeEntries + decorated.getValue(selectedTab)
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (stacks.getValue(selectedTab).size == 1) {
                ReAnimeBottomBar(selectedTab) { selectedTab = it }
            }
        }
    ) { padding ->
        NavDisplay(
            entries = entries,
            onBack = onBack,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding)
        )
    }
}

internal fun MutableList<NavKey>.openFromHome(destination: NavKey) {
    if (lastOrNull() == HomeKey) add(destination)
}

internal fun MutableList<NavKey>.popDestination() {
    if (size > 1) removeLastOrNull()
}
