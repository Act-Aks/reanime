package com.reanime.feature.details.presentation.di

import com.reanime.feature.details.domain.AnimeRequest
import com.reanime.feature.details.presentation.AnimePreviewScreenViewModel
import com.reanime.feature.details.presentation.DetailsScreenViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val detailsPresentationModule = module {
    viewModel { (request: AnimeRequest) -> AnimePreviewScreenViewModel(request, get()) }
    viewModel { (request: AnimeRequest) -> DetailsScreenViewModel(request, get(), get(), get()) }
}
