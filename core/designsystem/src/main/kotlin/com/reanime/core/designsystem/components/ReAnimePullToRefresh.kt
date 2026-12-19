package com.reanime.core.designsystem.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReAnimePullToRefresh(
    refreshing: Boolean,
    enabled: Boolean,
    refreshLabel: String,
    refreshingLabel: String,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    indicatorInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    content: @Composable () -> Unit
) {
    val state = rememberPullToRefreshState()
    val colors = MaterialTheme.colorScheme
    PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = modifier.semantics {
            if (enabled) {
                customActions = listOf(
                    CustomAccessibilityAction(refreshLabel) {
                        onRefresh()
                        true
                    }
                )
            }
        },
        state = state,
        enabled = enabled,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = refreshing,
                modifier = Modifier.align(Alignment.TopCenter).windowInsetsPadding(indicatorInsets)
                    .semantics { if (refreshing) contentDescription = refreshingLabel },
                containerColor = colors.surfaceContainerHigh,
                color = colors.primary
            )
        }
    ) { content() }
}
