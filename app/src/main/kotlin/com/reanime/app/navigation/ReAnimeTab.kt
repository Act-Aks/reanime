package com.reanime.app.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.reanime.app.R
import com.reanime.feature.home.presentation.navigation.HomeKey
import com.reanime.feature.settings.presentation.navigation.SettingsKey

internal enum class ReAnimeTab(val root: NavKey, val label: Int, val icon: Int) {
    HOME(HomeKey, R.string.tab_home, R.drawable.ic_tab_home),
    SEARCH(SearchLanding, R.string.tab_search, R.drawable.ic_tab_search),
    LIBRARY(LibraryLanding, R.string.tab_library, R.drawable.ic_tab_library),
    SETTINGS(SettingsKey, R.string.tab_settings, R.drawable.ic_tab_settings)
}

@Composable
internal fun ReAnimeBottomBar(selected: ReAnimeTab, onSelect: (ReAnimeTab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column {
        HorizontalDivider(color = colors.outlineVariant)
        NavigationBar(containerColor = colors.surface, tonalElevation = 0.dp) {
            ReAnimeTab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = selected == tab,
                    onClick = { onSelect(tab) },
                    icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                    label = { Text(stringResource(tab.label)) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.primary,
                        selectedTextColor = colors.primary,
                        indicatorColor = colors.primaryContainer,
                        unselectedIconColor = colors.onSurfaceVariant,
                        unselectedTextColor = colors.onSurfaceVariant
                    )
                )
            }
        }
    }
}
