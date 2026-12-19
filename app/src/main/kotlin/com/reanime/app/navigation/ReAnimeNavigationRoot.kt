package com.reanime.app.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.reanime.core.designsystem.LocalBottomDockClearance
import com.reanime.core.domain.model.navigation.BottomTabLayout
import com.reanime.core.domain.model.navigation.BottomTabPreference
import com.reanime.feature.home.presentation.navigation.HomeKey
import com.reanime.feature.settings.presentation.navigation.SettingsKey
import kotlinx.coroutines.flow.filterNotNull
import org.koin.compose.koinInject

@Composable
internal fun ReAnimeNavigationRoot(preferences: BottomTabPreference = koinInject()) {
    val savedTabs = remember(preferences) { preferences.bottomTabs.filterNotNull() }
    val layout by savedTabs.collectAsStateWithLifecycle(initialValue = BottomTabLayout.Default)
    val visibleTabs = remember(layout) {
        layout.visible.map { preference -> ReAnimeTab.entries.first { it.preference == preference } }
    }
    var selectedTab by rememberSaveable { mutableStateOf(ReAnimeTab.HOME) }
    val activeTab = if (layout.isVisible(selectedTab.preference)) selectedTab else ReAnimeTab.HOME
    if (activeTab != selectedTab) SideEffect { selectedTab = activeTab }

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
                onHome = { selectedTab = ReAnimeTab.HOME },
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
    val entries = if (activeTab == ReAnimeTab.HOME) homeEntries else homeEntries + decorated.getValue(activeTab)
    DockedNavigationDisplay(entries, onBack, activeTab, visibleTabs, stacks.getValue(activeTab).size == 1) {
        selectedTab = it
    }
}

@Composable
private fun DockedNavigationDisplay(
    entries: List<NavEntry<NavKey>>,
    onBack: () -> Unit,
    activeTab: ReAnimeTab,
    visibleTabs: List<ReAnimeTab>,
    showDock: Boolean,
    onSelect: (ReAnimeTab) -> Unit
) {
    val scrollThreshold = with(LocalDensity.current) { 24.dp.toPx() }
    val dockScroll = remember(activeTab, showDock, scrollThreshold) { DockScrollState(scrollThreshold) }
    val systemBottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showDock) {
                ReAnimeBottomBar(visibleTabs, activeTab, dockScroll.compact, onSelect)
            }
        }
    ) { padding ->
        val clearance = (padding.calculateBottomPadding() - systemBottom).coerceAtLeast(0.dp)
        CompositionLocalProvider(LocalBottomDockClearance provides clearance) {
            NavDisplay(
                entries = entries,
                onBack = onBack,
                modifier = if (showDock) Modifier.nestedScroll(dockScroll) else Modifier
            )
        }
    }
}

internal fun MutableList<NavKey>.openFromHome(destination: NavKey) {
    if (lastOrNull() == HomeKey) add(destination)
}

internal fun MutableList<NavKey>.popDestination() {
    if (size > 1) removeLastOrNull()
}
