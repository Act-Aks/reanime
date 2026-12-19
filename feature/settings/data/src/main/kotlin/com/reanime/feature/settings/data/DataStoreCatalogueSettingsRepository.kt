package com.reanime.feature.settings.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Result
import com.reanime.feature.settings.domain.CatalogueSettingsRepository
import com.reanime.feature.settings.domain.SettingsError
import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen

internal class DataStoreCatalogueSettingsRepository(private val store: DataStore<Preferences>) :
    CatalogueSettingsRepository {
    override val mirror = store.data.map<Preferences, CatalogueMirror?> { preferences ->
        CatalogueMirror.entries.firstOrNull { it.name == preferences[MirrorKey] } ?: CatalogueMirror.CZ
    }.retryWhen { cause, _ ->
        if (cause !is IOException) return@retryWhen false
        emit(null)
        delay(READ_RETRY_DELAY_MILLIS)
        true
    }.distinctUntilChanged()

    override suspend fun setMirror(mirror: CatalogueMirror): Result<Unit, SettingsError> = try {
        store.edit { it[MirrorKey] = mirror.name }
        Result.Success(Unit)
    } catch (_: IOException) {
        Result.Failure(SettingsError.SAVE_FAILED)
    }

    private companion object {
        val MirrorKey = stringPreferencesKey("catalogue_mirror")
        const val READ_RETRY_DELAY_MILLIS = 5_000L
    }
}
