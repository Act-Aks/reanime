package com.reanime.source.reanime.di

import com.reanime.source.reanime.AnimeDetailsPageSource
import com.reanime.source.reanime.CataloguePageSource
import com.reanime.source.reanime.EpisodePageSource
import com.reanime.source.reanime.ReAnimeCatalogueSource
import com.reanime.source.reanime.ReAnimeDetailsSource
import com.reanime.source.reanime.ReAnimeEpisodeSource
import org.koin.dsl.module

val reAnimeSourceModule = module {
    single<CataloguePageSource> { ReAnimeCatalogueSource(get()) }
    single<AnimeDetailsPageSource> { ReAnimeDetailsSource(get()) }
    single<EpisodePageSource> { ReAnimeEpisodeSource(get()) }
}
