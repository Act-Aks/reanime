package com.reanime.source.reanime

import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Result
import com.reanime.core.network.di.networkModule
import com.reanime.source.reanime.di.reAnimeSourceModule
import kotlinx.coroutines.runBlocking
import org.koin.dsl.koinApplication

// Invoked explicitly with :source:reanime:probeCatalogue, not by JUnit or CI.
object LiveCatalogueProbe {
    @JvmStatic
    fun main(args: Array<String>) = runBlocking {
        val application = koinApplication {
            modules(networkModule("ReAnime catalogue integration probe"), reAnimeSourceModule)
        }
        try {
            when (val result = application.koin.get<CataloguePageSource>().home(CatalogueMirror.CZ)) {
                is Result.Success -> println(
                    "Catalogue fetched: ${result.data.sections.size} sections, " +
                        "${result.data.sections.sumOf { it.anime.size }} cards."
                )

                is Result.Failure -> {
                    println("Catalogue unavailable: ${result.error}. No challenge or access control was bypassed.")
                    error("Native catalogue probe did not succeed")
                }
            }
        } finally {
            application.close()
        }
    }
}
