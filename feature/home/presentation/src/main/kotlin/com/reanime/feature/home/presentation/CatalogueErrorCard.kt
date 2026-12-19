package com.reanime.feature.home.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.reanime.core.designsystem.ReAnimeSpacing
import com.reanime.core.designsystem.components.ReAnimeNotice
import com.reanime.feature.home.domain.CatalogueError

@Composable
internal fun CatalogueErrorCard(error: CatalogueError, onRetry: () -> Unit) {
    ReAnimeNotice(
        stringResource(error.messageResource()),
        Modifier.padding(horizontal = ReAnimeSpacing.screen),
        actionLabel = stringResource(R.string.retry),
        onAction = onRetry
    )
}

private fun CatalogueError.messageResource(): Int = when (this) {
    CatalogueError.NETWORK -> R.string.error_network
    CatalogueError.TIMEOUT -> R.string.error_timeout
    CatalogueError.ACCESS_BLOCKED -> R.string.error_blocked
    CatalogueError.RATE_LIMITED -> R.string.error_rate_limited
    CatalogueError.SOURCE_UNAVAILABLE -> R.string.error_unavailable
    CatalogueError.UNEXPECTED_RESPONSE -> R.string.error_response
    CatalogueError.RESPONSE_TOO_LARGE -> R.string.error_size
    CatalogueError.LAYOUT_CHANGED -> R.string.error_layout
}
