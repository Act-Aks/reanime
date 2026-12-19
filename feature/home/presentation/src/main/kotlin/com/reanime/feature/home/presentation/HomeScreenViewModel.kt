package com.reanime.feature.home.presentation

import androidx.lifecycle.viewModelScope
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.model.catalogue.CatalogueMirrorPreference
import com.reanime.core.domain.result.Result
import com.reanime.core.screen.ScreenViewModel
import com.reanime.feature.home.domain.CatalogueRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class HomeScreenViewModel(private val repository: CatalogueRepository, mirrorPreference: CatalogueMirrorPreference) :
    ScreenViewModel<HomeScreenState, HomeScreenAction>(HomeScreenState()) {
    private var request: Job? = null
    private var requestId = 0L

    init {
        viewModelScope.launch {
            mirrorPreference.mirror.collect { stored ->
                val mirror = stored ?: state.value.mirror
                if (request == null || mirror != state.value.mirror) load(mirror, refresh = false)
            }
        }
    }

    // Actions and state transitions are confined to the main thread.
    override fun onAction(action: HomeScreenAction) {
        when (action) {
            HomeScreenAction.Refresh, HomeScreenAction.Retry -> {
                val current = state.value
                if (request != null && !current.isRefreshing) load(current.mirror, refresh = true)
            }
        }
    }

    private fun load(mirror: CatalogueMirror, refresh: Boolean) {
        request?.cancel()
        val currentRequest = ++requestId
        change(HomeChange.Loading(mirror))
        request = viewModelScope.launch {
            val result = repository.home(mirror, refresh)
            // Generation guard also protects against a misbehaving, cancellation-ignoring source.
            if (currentRequest != requestId) return@launch
            when (result) {
                is Result.Success -> change(HomeChange.Loaded(mirror, result.data))
                is Result.Failure -> change(HomeChange.Failed(mirror, result.error))
            }
        }
    }

    private fun change(change: HomeChange) {
        updateState { reduce(it, change) }
    }
}
