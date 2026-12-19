package com.reanime.feature.settings.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.reanime.core.domain.model.appearance.AppAccent
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.model.navigation.BottomTabLayout
import com.reanime.core.domain.result.Result
import com.reanime.feature.settings.domain.AccentSettingsRepository
import com.reanime.feature.settings.domain.BottomTabSettingsRepository
import com.reanime.feature.settings.domain.CatalogueSettingsRepository
import com.reanime.feature.settings.domain.SettingsError
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen

internal class DataStoreSettingsRepository(private val store: DataStore<Preferences>) :
    AccentSettingsRepository,
    CatalogueSettingsRepository,
    BottomTabSettingsRepository {
    override val mirror = observe { preferences ->
        CatalogueMirror.entries.firstOrNull { it.name == preferences[MirrorKey] } ?: CatalogueMirror.CZ
    }
    override val bottomTabs = observe { BottomTabLayout.decode(it[BottomTabsKey]) }
    override val accent = observe { AppAccent.decode(it[AccentKey]) }

    private fun <T> observe(read: (Preferences) -> T): Flow<T?> = store.data.map<Preferences, T?>(read).retryWhen {
            cause,
            _
        ->
        if (cause !is IOException) return@retryWhen false
        emit(null)
        delay(READ_RETRY_DELAY_MILLIS)
        true
    }.distinctUntilChanged()

    override suspend fun setMirror(mirror: CatalogueMirror): Result<Unit, SettingsError> = save(MirrorKey, mirror.name)

    override suspend fun setAccent(accent: AppAccent): Result<Unit, SettingsError> = save(AccentKey, accent.id)

    override suspend fun setBottomTabs(layout: BottomTabLayout): Result<Unit, SettingsError> =
        save(BottomTabsKey, layout.encode())

    private suspend fun save(key: Preferences.Key<String>, value: String): Result<Unit, SettingsError> = try {
        store.edit { it[key] = value }
        Result.Success(Unit)
    } catch (_: IOException) {
        Result.Failure(SettingsError.SAVE_FAILED)
    }

    private companion object {
        val AccentKey = stringPreferencesKey("app_accent")
        val MirrorKey = stringPreferencesKey("catalogue_mirror")
        val BottomTabsKey = stringPreferencesKey("bottom_tabs")
        const val READ_RETRY_DELAY_MILLIS = 5_000L
    }
}
