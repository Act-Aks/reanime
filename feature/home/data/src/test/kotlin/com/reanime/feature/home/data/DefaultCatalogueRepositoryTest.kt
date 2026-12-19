package com.reanime.feature.home.data

import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Result
import com.reanime.feature.home.domain.CatalogueError
import com.reanime.feature.home.domain.CatalogueHome
import com.reanime.source.reanime.CataloguePageSource
import com.reanime.source.reanime.ReAnimeHome
import com.reanime.source.reanime.ReAnimeSourceError
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultCatalogueRepositoryTest {
    private val sourceSuccess = Result.Success(ReAnimeHome(emptyList()))

    @Test
    fun `fresh success is cached while explicit refresh bypasses cache`() = runTest {
        var requests = 0
        val repository = DefaultCatalogueRepository(
            CataloguePageSource {
                requests++
                sourceSuccess
            }
        )

        repository.home(CatalogueMirror.CZ)
        repository.home(CatalogueMirror.CZ)
        assertEquals(1, requests)
        repository.home(CatalogueMirror.CZ, refresh = true)
        assertEquals(2, requests)
    }

    @Test
    fun `cache expires and mirrors have independent entries`() = runTest {
        var requests = 0
        var now = 0L
        val repository = DefaultCatalogueRepository(
            CataloguePageSource {
                requests++
                sourceSuccess
            },
            nowMillis = { now }
        )

        repository.home(CatalogueMirror.CZ)
        repository.home(CatalogueMirror.BZ)
        assertEquals(2, requests)
        now = 300_000
        repository.home(CatalogueMirror.CZ)
        assertEquals(3, requests)
    }

    @Test
    fun `failures are not cached`() = runTest {
        var requests = 0
        val repository = DefaultCatalogueRepository(
            CataloguePageSource {
                requests++
                Result.Failure(ReAnimeSourceError.ACCESS_BLOCKED)
            }
        )

        assertEquals(Result.Failure(CatalogueError.ACCESS_BLOCKED), repository.home(CatalogueMirror.CZ))
        repository.home(CatalogueMirror.CZ)
        assertEquals(2, requests)
    }

    @Test
    fun `concurrent loads share a successful cache fill`() = runTest {
        var requests = 0
        val response = CompletableDeferred<Result<ReAnimeHome, ReAnimeSourceError>>()
        val repository = DefaultCatalogueRepository(
            CataloguePageSource {
                requests++
                response.await()
            }
        )

        val first = async { repository.home(CatalogueMirror.CZ) }
        val second = async { repository.home(CatalogueMirror.CZ) }
        runCurrent()
        assertEquals(1, requests)
        response.complete(sourceSuccess)
        val success = Result.Success(CatalogueHome(persistentListOf()))
        assertEquals(success, first.await())
        assertEquals(success, second.await())
        assertEquals(1, requests)
    }
}
