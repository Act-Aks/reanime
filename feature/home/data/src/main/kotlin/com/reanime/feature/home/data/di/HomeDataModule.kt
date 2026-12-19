package com.reanime.feature.home.data.di

import com.reanime.feature.home.data.DefaultCatalogueRepository
import com.reanime.feature.home.domain.CatalogueRepository
import org.koin.dsl.module

val homeDataModule = module {
    single<CatalogueRepository> { DefaultCatalogueRepository(get()) }
}
