package com.reanime.feature.home.presentation

import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.feature.home.domain.CatalogueError
import com.reanime.feature.home.domain.CatalogueHome

internal sealed interface HomeChange {
    data class Loading(val mirror: CatalogueMirror) : HomeChange
    data class Loaded(val mirror: CatalogueMirror, val home: CatalogueHome) : HomeChange
    data class Failed(val mirror: CatalogueMirror, val error: CatalogueError) : HomeChange
}

internal fun reduce(state: HomeScreenState, change: HomeChange): HomeScreenState = when (change) {
    is HomeChange.Loading -> {
        val catalogue = if (state.mirror == change.mirror) state.catalogue else HomeCatalogueState.Loading
        state.copy(
            mirror = change.mirror,
            catalogue = when (catalogue) {
                HomeCatalogueState.Loading -> catalogue
                is HomeCatalogueState.Content -> catalogue.copy(refreshing = true, refreshError = null)
                is HomeCatalogueState.Error -> catalogue.copy(refreshing = true)
            }
        )
    }

    is HomeChange.Loaded -> if (state.mirror == change.mirror) {
        state.copy(catalogue = HomeCatalogueState.Content(change.home))
    } else {
        state
    }

    is HomeChange.Failed -> if (state.mirror == change.mirror) {
        val content = state.catalogue as? HomeCatalogueState.Content
        state.copy(
            catalogue = content?.copy(refreshing = false, refreshError = change.error)
                ?: HomeCatalogueState.Error(change.error)
        )
    } else {
        state
    }
}
