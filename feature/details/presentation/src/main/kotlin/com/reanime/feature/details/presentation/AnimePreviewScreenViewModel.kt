package com.reanime.feature.details.presentation

import androidx.lifecycle.viewModelScope
import com.reanime.core.domain.result.Result
import com.reanime.core.screen.ScreenViewModel
import com.reanime.feature.details.domain.AnimeDetailsRepository
import com.reanime.feature.details.domain.AnimeRequest
import kotlinx.coroutines.launch

internal class AnimePreviewScreenViewModel(
    private val request: AnimeRequest,
    private val repository: AnimeDetailsRepository
) : ScreenViewModel<AnimePreviewScreenState, AnimePreviewScreenAction>(AnimePreviewScreenState.Loading) {
    init {
        load()
    }

    override fun onAction(action: AnimePreviewScreenAction) {
        when (action) {
            AnimePreviewScreenAction.Retry -> if (state.value is AnimePreviewScreenState.Error) load()
        }
    }

    private fun load() {
        updateState { AnimePreviewScreenState.Loading }
        viewModelScope.launch {
            val next = when (val result = repository.details(request)) {
                is Result.Success -> AnimePreviewScreenState.Content(result.data)
                is Result.Failure -> AnimePreviewScreenState.Error(result.error)
            }
            updateState { next }
        }
    }
}
