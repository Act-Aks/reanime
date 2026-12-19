package com.reanime.source.reanime

import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Error

data class ReAnimeCard(val id: String, val title: String, val posterUrl: String?)

enum class ReAnimeSectionKind { LATEST_EPISODES, NEW_ON_SITE, UPCOMING }

data class ReAnimeSection(val kind: ReAnimeSectionKind, val anime: List<ReAnimeCard>)

data class ReAnimeHome(val sections: List<ReAnimeSection>)

data class ReAnimeRequest(val animeId: String, val mirror: CatalogueMirror)

data class ReAnimeFact(val label: String, val value: String)

data class ReAnimeDetails(
    val anime: ReAnimeCard,
    val alternativeTitle: String?,
    val synopsis: String?,
    val facts: List<ReAnimeFact>,
    val genres: List<String>
)

enum class ReAnimeEpisodeLanguage { SUB, DUB }

data class ReAnimeEpisode(
    val number: String,
    val title: String,
    val synopsis: String?,
    val languages: Set<ReAnimeEpisodeLanguage>,
    val aired: String?,
    val thumbnailUrl: String?
)

data class ReAnimeEpisodeListing(val animeId: String, val episodes: List<ReAnimeEpisode>, val reportedCount: Int?) {
    val isPartial: Boolean get() = reportedCount != null && episodes.size < reportedCount
}

enum class ReAnimeSourceError : Error {
    INVALID_ID,
    NETWORK,
    TIMEOUT,
    ACCESS_BLOCKED,
    RATE_LIMITED,
    NOT_FOUND,
    SOURCE_UNAVAILABLE,
    UNEXPECTED_RESPONSE,
    RESPONSE_TOO_LARGE,
    LAYOUT_CHANGED,
    IDENTITY_MISMATCH
}
