package com.reanime.feature.details.domain

import com.reanime.core.domain.model.catalogue.AnimeSummary
import com.reanime.core.domain.result.Result
import kotlinx.collections.immutable.PersistentList

data class AnimeDetails(
    val anime: AnimeSummary,
    val alternativeTitle: String?,
    val synopsis: String?,
    val facts: PersistentList<AnimeFact>,
    val genres: PersistentList<String>
)

interface AnimeDetailsRepository {
    suspend fun details(request: AnimeRequest): Result<AnimeDetails, DetailsError>
}
