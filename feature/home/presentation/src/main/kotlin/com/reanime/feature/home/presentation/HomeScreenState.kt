package com.reanime.feature.home.presentation

import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.screen.ScreenState
import com.reanime.feature.home.domain.CatalogueError
import com.reanime.feature.home.domain.CatalogueHome

data class HomeScreenState(
    val mirror: CatalogueMirror = CatalogueMirror.CZ,
    val catalogue: HomeCatalogueState = HomeCatalogueState.Loading
) : ScreenState

sealed interface HomeCatalogueState {
    data object Loading : HomeCatalogueState
    data class Content(
        val home: CatalogueHome,
        val refreshing: Boolean = false,
        val refreshError: CatalogueError? = null
    ) : HomeCatalogueState

    data class Error(val reason: CatalogueError) : HomeCatalogueState
}
