package com.reanime.source.reanime

import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Result
import com.reanime.core.network.NetworkClient
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun interface CataloguePageSource {
    suspend fun home(mirror: CatalogueMirror): Result<ReAnimeHome, ReAnimeSourceError>
}

internal class ReAnimeCatalogueSource(
    private val network: NetworkClient,
    private val parser: ReAnimeHomeParser = ReAnimeHomeParser(),
    private val parsingDispatcher: CoroutineDispatcher = Dispatchers.Default
) : CataloguePageSource {
    override suspend fun home(mirror: CatalogueMirror): Result<ReAnimeHome, ReAnimeSourceError> =
        when (val response = network.getHtml("https://${mirror.host}/home")) {
            is Result.Success -> withContext(parsingDispatcher) { parser.parse(response.data, mirror) }
            is Result.Failure -> Result.Failure(response.error.toSourceError())
        }
}
