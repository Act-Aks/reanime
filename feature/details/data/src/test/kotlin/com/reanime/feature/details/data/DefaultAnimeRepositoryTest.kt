package com.reanime.feature.details.data

import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Result
import com.reanime.feature.details.domain.AnimeRequest
import com.reanime.feature.details.domain.DetailsError
import com.reanime.feature.details.domain.EpisodeLanguage
import com.reanime.source.reanime.ReAnimeEpisode
import com.reanime.source.reanime.ReAnimeEpisodeLanguage
import com.reanime.source.reanime.ReAnimeEpisodeListing
import com.reanime.source.reanime.ReAnimeSourceError
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultAnimeRepositoryTest {
    @Test
    fun `details failure does not affect mapped episode metadata`() = runTest {
        val request = AnimeRequest("test-123", CatalogueMirror.BZ)
        val repository = DefaultAnimeRepository(
            detailsSource = { Result.Failure(ReAnimeSourceError.IDENTITY_MISMATCH) },
            episodeSource = { sourceRequest ->
                assertEquals(request.animeId, sourceRequest.animeId)
                assertEquals(request.mirror, sourceRequest.mirror)
                val episode = ReAnimeEpisode("1.5", "Special", null, setOf(ReAnimeEpisodeLanguage.DUB), null, null)
                Result.Success(ReAnimeEpisodeListing(sourceRequest.animeId, listOf(episode), 2))
            }
        )

        assertEquals(Result.Failure(DetailsError.IDENTITY_MISMATCH), repository.details(request))
        val listing = (repository.episodes(request) as Result.Success).data
        assertTrue(listing.isPartial)
        assertEquals("1.5", listing.episodes.single().number)
        assertEquals(setOf(EpisodeLanguage.DUB), listing.episodes.single().languages)
    }
}
