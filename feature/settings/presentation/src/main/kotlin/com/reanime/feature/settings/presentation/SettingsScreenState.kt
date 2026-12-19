package com.reanime.feature.settings.presentation

import com.reanime.core.domain.model.appearance.AppAccent
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.model.navigation.BottomTabLayout
import com.reanime.core.screen.ScreenState
import com.reanime.feature.settings.domain.SettingsError

internal data class SettingsScreenState(
    val mirror: CatalogueMirror? = null,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val saveError: SettingsError? = null,
    val tabs: BottomTabLayout? = null,
    val tabsLoading: Boolean = true,
    val tabDraft: BottomTabLayout? = null,
    val tabsSaving: Boolean = false,
    val tabSaveError: SettingsError? = null,
    val accent: AppAccent? = null,
    val accentLoading: Boolean = true,
    val accentSaving: Boolean = false,
    val accentSaveError: SettingsError? = null
) : ScreenState
