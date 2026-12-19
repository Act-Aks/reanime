package com.reanime.feature.details.data.di

import com.reanime.feature.details.data.DefaultAnimeRepository
import com.reanime.feature.details.domain.AnimeDetailsRepository
import com.reanime.feature.details.domain.EpisodeRepository
import org.koin.dsl.binds
import org.koin.dsl.module

val detailsDataModule = module {
    single { DefaultAnimeRepository(get(), get()) } binds arrayOf(
        AnimeDetailsRepository::class,
        EpisodeRepository::class
    )
}
