package com.reanime.source.reanime

import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Result
import com.reanime.core.network.di.networkModule
import com.reanime.source.reanime.di.reAnimeSourceModule
import kotlinx.coroutines.runBlocking
import org.koin.dsl.koinApplication

// Explicit opt-in; two HTML requests, no scripts/embeds/media hosts, never part of JUnit/CI.
object LiveDetailsProbe {
    @JvmStatic
    fun main(args: Array<String>) = runBlocking {
        val request = ReAnimeRequest(args.firstOrNull() ?: "red-river-nb73wr", CatalogueMirror.CZ)
        val application = koinApplication {
            modules(networkModule("ReAnime metadata integration probe"), reAnimeSourceModule)
        }
        try {
            val details = application.koin.get<AnimeDetailsPageSource>().details(request).requireData("Details")
            val episodes = application.koin.get<EpisodePageSource>().episodes(request).requireData("Episode metadata")
            val hasSynopsis = !details.synopsis.isNullOrBlank()
            println(
                "Details fetched: ${details.facts.size} facts, ${details.genres.size} genres, " +
                    "synopsis=$hasSynopsis; ${episodes.episodes.size} episode cards, " +
                    "reported=${episodes.reportedCount}, partial=${episodes.isPartial}."
            )
        } finally {
            application.close()
        }
    }
}

private fun <T> Result<T, ReAnimeSourceError>.requireData(label: String): T = when (this) {
    is Result.Success -> data
    is Result.Failure -> error("$label unavailable: $error")
}
