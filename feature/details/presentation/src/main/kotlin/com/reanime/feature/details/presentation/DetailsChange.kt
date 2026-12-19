package com.reanime.feature.details.presentation

import com.reanime.feature.details.domain.AnimeDetails
import com.reanime.feature.details.domain.DetailsError
import com.reanime.feature.details.domain.EpisodeError
import com.reanime.feature.details.domain.EpisodeListing

internal sealed interface DetailsChange {
    data object LoadingDetails : DetailsChange
    data class LoadedDetails(val data: AnimeDetails) : DetailsChange
    data class FailedDetails(val error: DetailsError) : DetailsChange
    data object LoadingEpisodes : DetailsChange
    data class LoadedEpisodes(val data: EpisodeListing) : DetailsChange
    data class FailedEpisodes(val error: EpisodeError) : DetailsChange
    data object ToggleSynopsis : DetailsChange
    data class FilterEpisodes(val filter: EpisodeFilter) : DetailsChange
    data class SelectEpisode(val number: String) : DetailsChange
}

internal fun reduce(state: DetailsScreenState, change: DetailsChange): DetailsScreenState = when (change) {
    DetailsChange.LoadingDetails -> state.copy(
        details = (state.details as? DetailsContentState.Content)
            ?.copy(refreshing = true, refreshError = null) ?: DetailsContentState.Loading
    )

    is DetailsChange.LoadedDetails -> state.copy(details = DetailsContentState.Content(change.data))

    is DetailsChange.FailedDetails -> state.copy(
        details = (state.details as? DetailsContentState.Content)
            ?.copy(refreshing = false, refreshError = change.error) ?: DetailsContentState.Error(change.error)
    )

    DetailsChange.LoadingEpisodes -> state.copy(
        episodes = (state.episodes as? EpisodesContentState.Content)
            ?.copy(refreshing = true, refreshError = null) ?: EpisodesContentState.Loading
    )

    is DetailsChange.LoadedEpisodes -> state.copy(
        episodes = EpisodesContentState.Content(change.data),
        selectedEpisode = state.selectedEpisode?.takeIf { selected ->
            change.data.episodes.any { it.number == selected }
        }
    )

    is DetailsChange.FailedEpisodes -> state.copy(
        episodes = (state.episodes as? EpisodesContentState.Content)
            ?.copy(refreshing = false, refreshError = change.error) ?: EpisodesContentState.Error(change.error)
    )

    DetailsChange.ToggleSynopsis -> state.copy(synopsisExpanded = !state.synopsisExpanded)

    is DetailsChange.FilterEpisodes -> state.copy(filter = change.filter, selectedEpisode = null)

    is DetailsChange.SelectEpisode -> selectEpisode(state, change.number)
}

private fun selectEpisode(state: DetailsScreenState, number: String): DetailsScreenState =
    if (state.visibleEpisodes.any { it.number == number }) {
        state.copy(selectedEpisode = number.takeUnless { it == state.selectedEpisode })
    } else {
        state
    }
