package com.reanime.feature.settings.data.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.reanime.core.domain.model.catalogue.CatalogueMirrorPreference
import com.reanime.feature.settings.data.DataStoreCatalogueSettingsRepository
import com.reanime.feature.settings.domain.CatalogueSettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module

private val Context.settingsStore by preferencesDataStore(name = "settings")

val settingsDataModule = module {
    single<CatalogueSettingsRepository> { DataStoreCatalogueSettingsRepository(androidContext().settingsStore) } bind
        CatalogueMirrorPreference::class
}
