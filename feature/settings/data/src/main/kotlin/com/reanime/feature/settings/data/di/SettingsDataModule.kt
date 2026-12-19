package com.reanime.feature.settings.data.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.reanime.core.domain.model.appearance.AccentPreference
import com.reanime.core.domain.model.catalogue.CatalogueMirrorPreference
import com.reanime.core.domain.model.navigation.BottomTabPreference
import com.reanime.feature.settings.data.DataStoreSettingsRepository
import com.reanime.feature.settings.domain.AccentSettingsRepository
import com.reanime.feature.settings.domain.BottomTabSettingsRepository
import com.reanime.feature.settings.domain.CatalogueSettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.binds
import org.koin.dsl.module

private val Context.settingsStore by preferencesDataStore(name = "settings")

val settingsDataModule = module {
    single { DataStoreSettingsRepository(androidContext().settingsStore) } binds arrayOf(
        AccentSettingsRepository::class,
        AccentPreference::class,
        CatalogueSettingsRepository::class,
        CatalogueMirrorPreference::class,
        BottomTabSettingsRepository::class,
        BottomTabPreference::class
    )
}
