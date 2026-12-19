package com.reanime.feature.details.presentation

import com.reanime.core.domain.model.catalogue.AnimeSummary
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.feature.details.domain.AnimeDetails
import com.reanime.feature.details.domain.AnimeRequest
import com.reanime.feature.details.domain.Episode
import com.reanime.feature.details.domain.EpisodeLanguage
import com.reanime.feature.details.domain.EpisodeListing
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

internal object DetailsFixtures {
    val request = AnimeRequest("moon-garden-abc123", CatalogueMirror.CZ)
    fun details(request: AnimeRequest = this.request): AnimeDetails = AnimeDetails(
        AnimeSummary(request.animeId, request.animeId, null),
        null,
        "Synopsis",
        persistentListOf(),
        persistentListOf()
    )

    fun episodes(request: AnimeRequest = this.request): EpisodeListing = EpisodeListing(
        request.animeId,
        persistentListOf(
            Episode("1", "First", "First synopsis", persistentSetOf(EpisodeLanguage.SUB), null, null),
            Episode("2", "Second", null, persistentSetOf(EpisodeLanguage.DUB), null, null)
        ),
        2
    )
}
