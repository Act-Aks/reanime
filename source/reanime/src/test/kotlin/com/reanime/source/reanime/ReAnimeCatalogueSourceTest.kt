package com.reanime.source.reanime

import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Result
import com.reanime.core.network.NetworkClient
import com.reanime.core.network.NetworkError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReAnimeCatalogueSourceTest {
    @Test
    fun `selected mirror endpoint is passed to the injected transport`() = runTest {
        val requestedUrls = mutableListOf<String>()
        val network = NetworkClient { url ->
            requestedUrls += url
            Result.Success(homeFixture())
        }

        val result = ReAnimeCatalogueSource(network).home(CatalogueMirror.BZ)

        assertTrue(result is Result.Success)
        assertEquals(listOf("https://reanime.bz/home"), requestedUrls)
    }

    @Test
    fun `transport failures map to feature-owned errors without retrying`() = runTest {
        val cases = mapOf(
            NetworkError.Connection to ReAnimeSourceError.NETWORK,
            NetworkError.Timeout to ReAnimeSourceError.TIMEOUT,
            NetworkError.InvalidRequest to ReAnimeSourceError.UNEXPECTED_RESPONSE,
            NetworkError.UnexpectedResponse to ReAnimeSourceError.UNEXPECTED_RESPONSE,
            NetworkError.ResponseTooLarge to ReAnimeSourceError.RESPONSE_TOO_LARGE,
            NetworkError.Http(401) to ReAnimeSourceError.ACCESS_BLOCKED,
            NetworkError.Http(403) to ReAnimeSourceError.ACCESS_BLOCKED,
            NetworkError.Http(429) to ReAnimeSourceError.RATE_LIMITED,
            NetworkError.Http(503) to ReAnimeSourceError.SOURCE_UNAVAILABLE,
            NetworkError.Http(404) to ReAnimeSourceError.NOT_FOUND,
            NetworkError.Http(302) to ReAnimeSourceError.UNEXPECTED_RESPONSE
        )
        cases.forEach { (error, expected) ->
            var requests = 0
            val source = ReAnimeCatalogueSource(
                NetworkClient {
                    requests++
                    Result.Failure(error)
                }
            )

            assertEquals(Result.Failure(expected), source.home(CatalogueMirror.CZ))
            assertEquals(1, requests)
        }
    }

    @Test(expected = CancellationException::class)
    fun `source does not convert cancellation into a result`() = runTest {
        ReAnimeCatalogueSource(NetworkClient { throw CancellationException("cancelled") })
            .home(CatalogueMirror.CZ)
    }
}
