package com.reanime.feature.settings.domain

import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.model.catalogue.CatalogueMirrorPreference
import com.reanime.core.domain.result.Error
import com.reanime.core.domain.result.Result

interface CatalogueSettingsRepository : CatalogueMirrorPreference {
    suspend fun setMirror(mirror: CatalogueMirror): Result<Unit, SettingsError>
}

enum class SettingsError : Error { SAVE_FAILED }
