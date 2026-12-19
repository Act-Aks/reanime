package com.reanime.feature.details.presentation

import com.reanime.core.screen.ScreenState
import com.reanime.feature.details.domain.AnimeDetails
import com.reanime.feature.details.domain.DetailsError
import com.reanime.feature.details.domain.Episode
import com.reanime.feature.details.domain.EpisodeError
import com.reanime.feature.details.domain.EpisodeLanguage
import com.reanime.feature.details.domain.EpisodeListing
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

enum class EpisodeFilter { ALL, SUB, DUB }

data class DetailsScreenState(
    val details: DetailsContentState = DetailsContentState.Loading,
    val episodes: EpisodesContentState = EpisodesContentState.Loading,
    val filter: EpisodeFilter = EpisodeFilter.ALL,
    val selectedEpisode: String? = null,
    val synopsisExpanded: Boolean = false,
    val refreshingAll: Boolean = false
) : ScreenState {
    val showsSkeleton: Boolean
        get() = details is DetailsContentState.Loading || episodes is EpisodesContentState.Loading

    val isRefreshing: Boolean
        get() = refreshingAll ||
            (details as? DetailsContentState.Content)?.refreshing == true ||
            (episodes as? EpisodesContentState.Content)?.refreshing == true

    val isLoading: Boolean get() = showsSkeleton || isRefreshing

    val visibleEpisodes: PersistentList<Episode>
        get() {
            val listing = (episodes as? EpisodesContentState.Content)?.data ?: return persistentListOf()
            return when (filter) {
                EpisodeFilter.ALL -> listing.episodes
                EpisodeFilter.SUB -> listing.episodes.filter { EpisodeLanguage.SUB in it.languages }.toPersistentList()
                EpisodeFilter.DUB -> listing.episodes.filter { EpisodeLanguage.DUB in it.languages }.toPersistentList()
            }
        }
}

sealed interface DetailsContentState {
    data object Loading : DetailsContentState
    data class Content(
        val data: AnimeDetails,
        val refreshing: Boolean = false,
        val refreshError: DetailsError? = null
    ) : DetailsContentState

    data class Error(val reason: DetailsError) : DetailsContentState
}

sealed interface EpisodesContentState {
    data object Loading : EpisodesContentState
    data class Content(
        val data: EpisodeListing,
        val refreshing: Boolean = false,
        val refreshError: EpisodeError? = null
    ) : EpisodesContentState

    data class Error(val reason: EpisodeError) : EpisodesContentState
}
