package com.reanime.feature.settings.domain

import com.reanime.core.domain.model.appearance.AccentPreference
import com.reanime.core.domain.model.appearance.AppAccent
import com.reanime.core.domain.result.Result

interface AccentSettingsRepository : AccentPreference {
    suspend fun setAccent(accent: AppAccent): Result<Unit, SettingsError>
}
