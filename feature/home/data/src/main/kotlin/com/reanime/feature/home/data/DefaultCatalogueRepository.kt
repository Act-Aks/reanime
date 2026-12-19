package com.reanime.feature.home.data

import com.reanime.core.domain.model.catalogue.AnimeSummary
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Result
import com.reanime.core.domain.result.map
import com.reanime.core.domain.result.mapError
import com.reanime.feature.home.domain.CatalogueError
import com.reanime.feature.home.domain.CatalogueHome
import com.reanime.feature.home.domain.CatalogueRepository
import com.reanime.feature.home.domain.CatalogueSection
import com.reanime.feature.home.domain.CatalogueSectionKind
import com.reanime.source.reanime.CataloguePageSource
import com.reanime.source.reanime.ReAnimeHome
import com.reanime.source.reanime.ReAnimeSectionKind
import com.reanime.source.reanime.ReAnimeSourceError
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class DefaultCatalogueRepository(
    private val source: CataloguePageSource,
    private val nowMillis: () -> Long = { System.nanoTime() / NANOS_PER_MILLISECOND }
) : CatalogueRepository {
    private val mutex = Mutex()
    private val cache = mutableMapOf<CatalogueMirror, CachedHome>()

    override suspend fun home(mirror: CatalogueMirror, refresh: Boolean): Result<CatalogueHome, CatalogueError> =
        mutex.withLock {
            val cached = cache[mirror]
            if (!refresh && cached != null && nowMillis() - cached.savedAt < CACHE_LIFETIME_MILLIS) {
                return@withLock cached.result
            }
            source.home(
                mirror
            ).map(ReAnimeHome::toDomain).mapError(ReAnimeSourceError::toCatalogueError).also { result ->
                if (result is Result.Success) cache[mirror] = CachedHome(result, nowMillis())
            }
        }

    private data class CachedHome(val result: Result.Success<CatalogueHome>, val savedAt: Long)

    private companion object {
        const val CACHE_LIFETIME_MILLIS = 5 * 60 * 1000L
        const val NANOS_PER_MILLISECOND = 1_000_000L
    }
}

private fun ReAnimeHome.toDomain(): CatalogueHome = CatalogueHome(
    sections.map { section ->
        val kind = when (section.kind) {
            ReAnimeSectionKind.LATEST_EPISODES -> CatalogueSectionKind.LATEST_EPISODES
            ReAnimeSectionKind.NEW_ON_SITE -> CatalogueSectionKind.NEW_ON_SITE
            ReAnimeSectionKind.UPCOMING -> CatalogueSectionKind.UPCOMING
        }
        CatalogueSection(kind, section.anime.map { AnimeSummary(it.id, it.title, it.posterUrl) }.toPersistentList())
    }.toPersistentList()
)

private fun ReAnimeSourceError.toCatalogueError(): CatalogueError = when (this) {
    ReAnimeSourceError.NETWORK -> CatalogueError.NETWORK

    ReAnimeSourceError.TIMEOUT -> CatalogueError.TIMEOUT

    ReAnimeSourceError.ACCESS_BLOCKED -> CatalogueError.ACCESS_BLOCKED

    ReAnimeSourceError.RATE_LIMITED -> CatalogueError.RATE_LIMITED

    ReAnimeSourceError.SOURCE_UNAVAILABLE -> CatalogueError.SOURCE_UNAVAILABLE

    ReAnimeSourceError.RESPONSE_TOO_LARGE -> CatalogueError.RESPONSE_TOO_LARGE

    ReAnimeSourceError.LAYOUT_CHANGED -> CatalogueError.LAYOUT_CHANGED

    ReAnimeSourceError.INVALID_ID,
    ReAnimeSourceError.NOT_FOUND,
    ReAnimeSourceError.IDENTITY_MISMATCH,
    ReAnimeSourceError.UNEXPECTED_RESPONSE -> CatalogueError.UNEXPECTED_RESPONSE
}
