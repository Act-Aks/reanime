package com.reanime.app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.reanime.feature.home.presentation.navigation.HomeKey

@Composable
internal fun ReAnimeNavigationRoot() {
    val backStack = rememberNavBackStack(appSavedStateConfiguration, HomeKey)
    val onBack: () -> Unit = { backStack.popDestination() }
    NavDisplay(
        backStack = backStack,
        onBack = onBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            reAnimeEntries(onOpenFromHome = backStack::openFromHome, onBack = onBack)
        }
    )
}

internal fun MutableList<NavKey>.openFromHome(destination: NavKey) {
    if (lastOrNull() == HomeKey) add(destination)
}

internal fun MutableList<NavKey>.popDestination() {
    if (size > 1) removeLastOrNull()
}
