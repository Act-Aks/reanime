package com.reanime.feature.home.domain

import com.reanime.core.domain.model.catalogue.AnimeSummary
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Error
import com.reanime.core.domain.result.Result
import kotlinx.collections.immutable.PersistentList

enum class CatalogueSectionKind {
    LATEST_EPISODES,
    NEW_ON_SITE,
    UPCOMING
}

data class CatalogueSection(val kind: CatalogueSectionKind, val anime: PersistentList<AnimeSummary>)

data class CatalogueHome(val sections: PersistentList<CatalogueSection>)

enum class CatalogueError : Error {
    NETWORK,
    TIMEOUT,
    ACCESS_BLOCKED,
    RATE_LIMITED,
    SOURCE_UNAVAILABLE,
    UNEXPECTED_RESPONSE,
    RESPONSE_TOO_LARGE,
    LAYOUT_CHANGED
}

interface CatalogueRepository {
    suspend fun home(mirror: CatalogueMirror, refresh: Boolean = false): Result<CatalogueHome, CatalogueError>
}
