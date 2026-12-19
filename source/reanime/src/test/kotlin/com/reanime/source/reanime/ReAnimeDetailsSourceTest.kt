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

class ReAnimeDetailsSourceTest {
    private val request = ReAnimeRequest("moon-garden-abc123", CatalogueMirror.BZ)

    @Test
    fun `details and episodes request only their selected mirror HTML pages`() = runTest {
        val urls = mutableListOf<String>()
        val network = NetworkClient { url ->
            urls += url
            Result.Success(if (url.contains("/anime/")) detailsFixture() else episodeFixture())
        }
        assertTrue(ReAnimeDetailsSource(network).details(request) is Result.Success)
        assertTrue(ReAnimeEpisodeSource(network).episodes(request) is Result.Success)
        assertEquals(
            listOf("https://reanime.bz/anime/moon-garden-abc123", "https://reanime.bz/watch/moon-garden-abc123?ep=1"),
            urls
        )
    }

    @Test
    fun `malformed IDs never reach the transport`() = runTest {
        var requests = 0
        val network = NetworkClient {
            requests++
            Result.Success("unexpected")
        }
        listOf("../evil", "id?ep=2", "id/123", "", "x".repeat(201)).forEach { id ->
            val invalid = request.copy(animeId = id)
            assertEquals(Result.Failure(ReAnimeSourceError.INVALID_ID), ReAnimeDetailsSource(network).details(invalid))
            assertEquals(Result.Failure(ReAnimeSourceError.INVALID_ID), ReAnimeEpisodeSource(network).episodes(invalid))
        }
        assertEquals(0, requests)
    }

    @Test
    fun `domain errors distinguish not found blocked and rate limited`() = runTest {
        val cases = listOf(
            Triple(NetworkError.Http(404), ReAnimeSourceError.NOT_FOUND, ReAnimeSourceError.NOT_FOUND),
            Triple(NetworkError.Http(403), ReAnimeSourceError.ACCESS_BLOCKED, ReAnimeSourceError.ACCESS_BLOCKED),
            Triple(NetworkError.Http(429), ReAnimeSourceError.RATE_LIMITED, ReAnimeSourceError.RATE_LIMITED),
            Triple(
                NetworkError.Http(503),
                ReAnimeSourceError.SOURCE_UNAVAILABLE,
                ReAnimeSourceError.SOURCE_UNAVAILABLE
            ),
            Triple(NetworkError.Timeout, ReAnimeSourceError.TIMEOUT, ReAnimeSourceError.TIMEOUT),
            Triple(NetworkError.Connection, ReAnimeSourceError.NETWORK, ReAnimeSourceError.NETWORK),
            Triple(
                NetworkError.ResponseTooLarge,
                ReAnimeSourceError.RESPONSE_TOO_LARGE,
                ReAnimeSourceError.RESPONSE_TOO_LARGE
            ),
            Triple(
                NetworkError.InvalidRequest,
                ReAnimeSourceError.UNEXPECTED_RESPONSE,
                ReAnimeSourceError.UNEXPECTED_RESPONSE
            ),
            Triple(
                NetworkError.UnexpectedResponse,
                ReAnimeSourceError.UNEXPECTED_RESPONSE,
                ReAnimeSourceError.UNEXPECTED_RESPONSE
            )
        )
        cases.forEach { (error, details, episodes) ->
            val network = NetworkClient { Result.Failure(error) }
            assertEquals(Result.Failure(details), ReAnimeDetailsSource(network).details(request))
            assertEquals(Result.Failure(episodes), ReAnimeEpisodeSource(network).episodes(request))
        }
    }

    @Test(expected = CancellationException::class)
    fun `episode cancellation propagates`() = runTest {
        ReAnimeEpisodeSource(NetworkClient { throw CancellationException("cancelled") }).episodes(request)
    }

    @Test(expected = CancellationException::class)
    fun `details cancellation propagates`() = runTest {
        ReAnimeDetailsSource(NetworkClient { throw CancellationException("cancelled") }).details(request)
    }
}
