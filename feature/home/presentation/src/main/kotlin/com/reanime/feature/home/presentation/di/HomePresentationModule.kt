package com.reanime.feature.home.presentation.di

import com.reanime.feature.home.presentation.HomeScreenViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val homePresentationModule = module {
    viewModelOf(::HomeScreenViewModel)
}
