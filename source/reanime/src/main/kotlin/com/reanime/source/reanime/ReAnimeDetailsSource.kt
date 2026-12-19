package com.reanime.source.reanime

import com.reanime.core.domain.model.catalogue.isCatalogueAnimeId
import com.reanime.core.domain.result.Result
import com.reanime.core.network.NetworkClient
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun interface AnimeDetailsPageSource {
    suspend fun details(request: ReAnimeRequest): Result<ReAnimeDetails, ReAnimeSourceError>
}

fun interface EpisodePageSource {
    suspend fun episodes(request: ReAnimeRequest): Result<ReAnimeEpisodeListing, ReAnimeSourceError>
}

internal class ReAnimeDetailsSource(
    private val network: NetworkClient,
    private val parser: ReAnimeDetailsParser = ReAnimeDetailsParser(),
    private val parsingDispatcher: CoroutineDispatcher = Dispatchers.Default
) : AnimeDetailsPageSource {
    override suspend fun details(request: ReAnimeRequest): Result<ReAnimeDetails, ReAnimeSourceError> {
        if (!isCatalogueAnimeId(request.animeId)) return Result.Failure(ReAnimeSourceError.INVALID_ID)
        return when (val response = network.getHtml("https://${request.mirror.host}/anime/${request.animeId}")) {
            is Result.Success -> withContext(parsingDispatcher) { parser.parse(response.data, request) }
            is Result.Failure -> Result.Failure(response.error.toSourceError())
        }
    }
}

internal class ReAnimeEpisodeSource(
    private val network: NetworkClient,
    private val parser: ReAnimeEpisodeParser = ReAnimeEpisodeParser(),
    private val parsingDispatcher: CoroutineDispatcher = Dispatchers.Default
) : EpisodePageSource {
    override suspend fun episodes(request: ReAnimeRequest): Result<ReAnimeEpisodeListing, ReAnimeSourceError> {
        if (!isCatalogueAnimeId(request.animeId)) return Result.Failure(ReAnimeSourceError.INVALID_ID)
        return when (val response = network.getHtml("https://${request.mirror.host}/watch/${request.animeId}?ep=1")) {
            is Result.Success -> withContext(parsingDispatcher) { parser.parse(response.data, request) }
            is Result.Failure -> Result.Failure(response.error.toSourceError())
        }
    }
}
