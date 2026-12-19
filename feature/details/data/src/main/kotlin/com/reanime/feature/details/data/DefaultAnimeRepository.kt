package com.reanime.feature.details.data

import com.reanime.core.domain.model.catalogue.AnimeSummary
import com.reanime.core.domain.result.Result
import com.reanime.core.domain.result.map
import com.reanime.core.domain.result.mapError
import com.reanime.feature.details.domain.AnimeDetails
import com.reanime.feature.details.domain.AnimeDetailsRepository
import com.reanime.feature.details.domain.AnimeFact
import com.reanime.feature.details.domain.AnimeRequest
import com.reanime.feature.details.domain.DetailsError
import com.reanime.feature.details.domain.Episode
import com.reanime.feature.details.domain.EpisodeError
import com.reanime.feature.details.domain.EpisodeLanguage
import com.reanime.feature.details.domain.EpisodeListing
import com.reanime.feature.details.domain.EpisodeRepository
import com.reanime.source.reanime.AnimeDetailsPageSource
import com.reanime.source.reanime.EpisodePageSource
import com.reanime.source.reanime.ReAnimeDetails
import com.reanime.source.reanime.ReAnimeEpisodeLanguage
import com.reanime.source.reanime.ReAnimeEpisodeListing
import com.reanime.source.reanime.ReAnimeRequest
import com.reanime.source.reanime.ReAnimeSourceError
import kotlinx.collections.immutable.toPersistentList
import kotlinx.collections.immutable.toPersistentSet

/** Data-layer adapter for independent contracts; screen state retains results across rotation. */
class DefaultAnimeRepository(
    private val detailsSource: AnimeDetailsPageSource,
    private val episodeSource: EpisodePageSource
) : AnimeDetailsRepository,
    EpisodeRepository {
    override suspend fun details(request: AnimeRequest): Result<AnimeDetails, DetailsError> =
        detailsSource.details(ReAnimeRequest(request.animeId, request.mirror))
            .map(ReAnimeDetails::toDomain)
            .mapError(ReAnimeSourceError::toDetailsError)

    override suspend fun episodes(request: AnimeRequest): Result<EpisodeListing, EpisodeError> =
        episodeSource.episodes(ReAnimeRequest(request.animeId, request.mirror))
            .map(ReAnimeEpisodeListing::toDomain)
            .mapError(ReAnimeSourceError::toEpisodeError)
}

private fun ReAnimeDetails.toDomain(): AnimeDetails = AnimeDetails(
    anime = AnimeSummary(anime.id, anime.title, anime.posterUrl),
    alternativeTitle = alternativeTitle,
    synopsis = synopsis,
    facts = facts.map { AnimeFact(it.label, it.value) }.toPersistentList(),
    genres = genres.toPersistentList()
)

private fun ReAnimeEpisodeListing.toDomain(): EpisodeListing = EpisodeListing(
    animeId = animeId,
    episodes = episodes.map { episode ->
        Episode(
            number = episode.number,
            title = episode.title,
            synopsis = episode.synopsis,
            languages = episode.languages.map { language ->
                when (language) {
                    ReAnimeEpisodeLanguage.SUB -> EpisodeLanguage.SUB
                    ReAnimeEpisodeLanguage.DUB -> EpisodeLanguage.DUB
                }
            }.toPersistentSet(),
            aired = episode.aired,
            thumbnailUrl = episode.thumbnailUrl
        )
    }.toPersistentList(),
    reportedCount = reportedCount
)

private fun ReAnimeSourceError.toDetailsError(): DetailsError = when (this) {
    ReAnimeSourceError.INVALID_ID -> DetailsError.INVALID_ID
    ReAnimeSourceError.NETWORK -> DetailsError.NETWORK
    ReAnimeSourceError.TIMEOUT -> DetailsError.TIMEOUT
    ReAnimeSourceError.ACCESS_BLOCKED -> DetailsError.ACCESS_BLOCKED
    ReAnimeSourceError.RATE_LIMITED -> DetailsError.RATE_LIMITED
    ReAnimeSourceError.NOT_FOUND -> DetailsError.NOT_FOUND
    ReAnimeSourceError.SOURCE_UNAVAILABLE -> DetailsError.SOURCE_UNAVAILABLE
    ReAnimeSourceError.UNEXPECTED_RESPONSE -> DetailsError.UNEXPECTED_RESPONSE
    ReAnimeSourceError.RESPONSE_TOO_LARGE -> DetailsError.RESPONSE_TOO_LARGE
    ReAnimeSourceError.LAYOUT_CHANGED -> DetailsError.LAYOUT_CHANGED
    ReAnimeSourceError.IDENTITY_MISMATCH -> DetailsError.IDENTITY_MISMATCH
}

private fun ReAnimeSourceError.toEpisodeError(): EpisodeError = when (this) {
    ReAnimeSourceError.INVALID_ID -> EpisodeError.INVALID_ID
    ReAnimeSourceError.NETWORK -> EpisodeError.NETWORK
    ReAnimeSourceError.TIMEOUT -> EpisodeError.TIMEOUT
    ReAnimeSourceError.ACCESS_BLOCKED -> EpisodeError.ACCESS_BLOCKED
    ReAnimeSourceError.RATE_LIMITED -> EpisodeError.RATE_LIMITED
    ReAnimeSourceError.NOT_FOUND -> EpisodeError.NOT_FOUND
    ReAnimeSourceError.SOURCE_UNAVAILABLE -> EpisodeError.SOURCE_UNAVAILABLE
    ReAnimeSourceError.UNEXPECTED_RESPONSE -> EpisodeError.UNEXPECTED_RESPONSE
    ReAnimeSourceError.RESPONSE_TOO_LARGE -> EpisodeError.RESPONSE_TOO_LARGE
    ReAnimeSourceError.LAYOUT_CHANGED -> EpisodeError.LAYOUT_CHANGED
    ReAnimeSourceError.IDENTITY_MISMATCH -> EpisodeError.IDENTITY_MISMATCH
}
