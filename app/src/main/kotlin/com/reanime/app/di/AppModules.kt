package com.reanime.app.di

import com.reanime.core.network.di.networkModule
import com.reanime.feature.details.data.di.detailsDataModule
import com.reanime.feature.details.presentation.di.detailsPresentationModule
import com.reanime.feature.home.data.di.homeDataModule
import com.reanime.feature.home.presentation.di.homePresentationModule
import com.reanime.feature.settings.data.di.settingsDataModule
import com.reanime.feature.settings.presentation.di.settingsPresentationModule
import com.reanime.source.reanime.di.reAnimeSourceModule
import org.koin.core.module.Module

internal fun appModules(userAgent: String): List<Module> = listOf(
    networkModule(userAgent),
    reAnimeSourceModule,
    homeDataModule,
    detailsDataModule,
    homePresentationModule,
    detailsPresentationModule,
    settingsDataModule,
    settingsPresentationModule
)
