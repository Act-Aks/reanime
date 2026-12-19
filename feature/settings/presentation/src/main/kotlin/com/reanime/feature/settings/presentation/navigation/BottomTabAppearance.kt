package com.reanime.feature.settings.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.reanime.core.designsystem.components.NavigationDockItem
import com.reanime.core.domain.model.navigation.BottomTab
import com.reanime.feature.settings.presentation.R

@Composable
fun bottomTabAppearance(tab: BottomTab): NavigationDockItem = when (tab) {
    BottomTab.HOME -> NavigationDockItem(stringResource(R.string.tab_home), painterResource(R.drawable.ic_tab_home))

    BottomTab.SEARCH -> NavigationDockItem(
        stringResource(R.string.tab_search),
        painterResource(R.drawable.ic_tab_search)
    )

    BottomTab.LIBRARY -> NavigationDockItem(
        stringResource(R.string.tab_library),
        painterResource(R.drawable.ic_tab_library)
    )

    BottomTab.SETTINGS -> NavigationDockItem(
        stringResource(R.string.tab_settings),
        painterResource(R.drawable.ic_tab_settings)
    )
}
