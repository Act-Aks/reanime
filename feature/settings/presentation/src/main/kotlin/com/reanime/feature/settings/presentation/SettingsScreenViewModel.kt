package com.reanime.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.result.Result
import com.reanime.feature.settings.domain.CatalogueSettingsRepository
import com.reanime.feature.settings.domain.SettingsError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal data class SettingsScreenState(
    val mirror: CatalogueMirror? = null,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val saveError: SettingsError? = null
)

internal sealed interface SettingsScreenAction {
    data class SelectMirror(val mirror: CatalogueMirror) : SettingsScreenAction
}

internal class SettingsScreenViewModel(private val repository: CatalogueSettingsRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(SettingsScreenState())
    val state = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.mirror.collect { mirror ->
                mutableState.update { it.copy(mirror = mirror, loading = false) }
            }
        }
    }

    fun onAction(action: SettingsScreenAction) {
        when (action) {
            is SettingsScreenAction.SelectMirror -> selectMirror(action.mirror)
        }
    }

    private fun selectMirror(mirror: CatalogueMirror) {
        val current = state.value
        if (current.mirror == null || current.saving || current.mirror == mirror) return
        mutableState.update { it.copy(saving = true, saveError = null) }
        viewModelScope.launch {
            when (val result = repository.setMirror(mirror)) {
                is Result.Success -> mutableState.update { it.copy(mirror = mirror, saving = false) }
                is Result.Failure -> mutableState.update { it.copy(saving = false, saveError = result.error) }
            }
        }
    }
}
