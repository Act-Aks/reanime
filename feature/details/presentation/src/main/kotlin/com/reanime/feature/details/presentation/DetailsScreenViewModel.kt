package com.reanime.feature.details.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.reanime.core.domain.result.Result
import com.reanime.core.screen.ScreenViewModel
import com.reanime.feature.details.domain.AnimeDetailsRepository
import com.reanime.feature.details.domain.AnimeRequest
import com.reanime.feature.details.domain.EpisodeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

class DetailsScreenViewModel(
    val request: AnimeRequest,
    private val savedStateHandle: SavedStateHandle,
    private val detailsRepository: AnimeDetailsRepository,
    private val episodeRepository: EpisodeRepository
) : ScreenViewModel<DetailsScreenState, DetailsScreenAction>(
    DetailsScreenState(
        filter = EpisodeFilter.entries.firstOrNull { it.name == savedStateHandle.get<String>(FILTER_KEY) }
            ?: EpisodeFilter.ALL,
        selectedEpisode = savedStateHandle[EPISODE_KEY],
        synopsisExpanded = savedStateHandle[SYNOPSIS_KEY] ?: false
    )
) {
    private var detailsJob: Job? = null
    private var episodesJob: Job? = null
    private var detailsRequestId = 0L
    private var episodeRequestId = 0L

    init {
        loadDetails()
        loadEpisodes()
    }

    override fun onAction(action: DetailsScreenAction) {
        when (action) {
            DetailsScreenAction.Refresh -> refresh()
            DetailsScreenAction.RetryDetails -> if (!state.value.refreshingAll) loadDetails()
            DetailsScreenAction.RetryEpisodes -> if (!state.value.refreshingAll) loadEpisodes()
            DetailsScreenAction.ToggleSynopsis -> change(DetailsChange.ToggleSynopsis)
            is DetailsScreenAction.FilterEpisodes -> change(DetailsChange.FilterEpisodes(action.filter))
            is DetailsScreenAction.SelectEpisode -> change(DetailsChange.SelectEpisode(action.number))
        }
    }

    private fun refresh() {
        if (state.value.isLoading) return
        updateState { it.copy(refreshingAll = true) }
        loadDetails()
        loadEpisodes()
        val requests = listOfNotNull(detailsJob, episodesJob)
        viewModelScope.launch {
            requests.joinAll()
            updateState { it.copy(refreshingAll = false) }
        }
    }

    private fun loadDetails() {
        detailsJob?.cancel()
        val current = ++detailsRequestId
        change(DetailsChange.LoadingDetails)
        detailsJob = viewModelScope.launch {
            val result = detailsRepository.details(request)
            if (current != detailsRequestId) return@launch
            when (result) {
                is Result.Success -> change(DetailsChange.LoadedDetails(result.data))
                is Result.Failure -> change(DetailsChange.FailedDetails(result.error))
            }
        }
    }

    private fun loadEpisodes() {
        episodesJob?.cancel()
        val current = ++episodeRequestId
        change(DetailsChange.LoadingEpisodes)
        episodesJob = viewModelScope.launch {
            val result = episodeRepository.episodes(request)
            if (current != episodeRequestId) return@launch
            when (result) {
                is Result.Success -> change(DetailsChange.LoadedEpisodes(result.data))
                is Result.Failure -> change(DetailsChange.FailedEpisodes(result.error))
            }
        }
    }

    private fun change(change: DetailsChange) {
        val next = updateState { reduce(it, change) }
        savedStateHandle[FILTER_KEY] = next.filter.name
        savedStateHandle[EPISODE_KEY] = next.selectedEpisode
        savedStateHandle[SYNOPSIS_KEY] = next.synopsisExpanded
    }

    private companion object {
        const val FILTER_KEY = "episodeFilter"
        const val EPISODE_KEY = "selectedEpisode"
        const val SYNOPSIS_KEY = "synopsisExpanded"
    }
}
