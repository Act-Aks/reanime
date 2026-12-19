package com.reanime.feature.settings.presentation.di

import com.reanime.feature.settings.presentation.SettingsScreenViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsPresentationModule = module {
    viewModelOf(::SettingsScreenViewModel)
}
