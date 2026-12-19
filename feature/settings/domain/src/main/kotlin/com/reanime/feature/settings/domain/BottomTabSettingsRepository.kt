package com.reanime.feature.settings.domain

import com.reanime.core.domain.model.navigation.BottomTabLayout
import com.reanime.core.domain.model.navigation.BottomTabPreference
import com.reanime.core.domain.result.Result

interface BottomTabSettingsRepository : BottomTabPreference {
    suspend fun setBottomTabs(layout: BottomTabLayout): Result<Unit, SettingsError>
}
