package com.reanime.feature.details.presentation

import com.reanime.core.screen.ScreenState
import com.reanime.feature.details.domain.AnimeDetails
import com.reanime.feature.details.domain.DetailsError

internal sealed interface AnimePreviewScreenState : ScreenState {
    data object Loading : AnimePreviewScreenState
    data class Content(val details: AnimeDetails) : AnimePreviewScreenState
    data class Error(val error: DetailsError) : AnimePreviewScreenState
}
