package com.reanime.feature.details.presentation

import com.reanime.core.screen.ScreenAction

sealed interface DetailsScreenAction : ScreenAction {
    data object Refresh : DetailsScreenAction
    data object RetryDetails : DetailsScreenAction
    data object RetryEpisodes : DetailsScreenAction
    data object ToggleSynopsis : DetailsScreenAction
    data class FilterEpisodes(val filter: EpisodeFilter) : DetailsScreenAction
    data class SelectEpisode(val number: String) : DetailsScreenAction
}
