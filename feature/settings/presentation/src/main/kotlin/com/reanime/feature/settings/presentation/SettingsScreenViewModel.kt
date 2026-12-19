package com.reanime.feature.settings.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.reanime.core.domain.model.appearance.AppAccent
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.model.navigation.BottomTabLayout
import com.reanime.core.domain.result.Result
import com.reanime.core.screen.ScreenViewModel
import com.reanime.feature.settings.domain.AccentSettingsRepository
import com.reanime.feature.settings.domain.BottomTabSettingsRepository
import com.reanime.feature.settings.domain.CatalogueSettingsRepository
import kotlinx.coroutines.launch

internal class SettingsScreenViewModel(
    private val repository: CatalogueSettingsRepository,
    private val tabRepository: BottomTabSettingsRepository,
    private val accentRepository: AccentSettingsRepository,
    private val savedStateHandle: SavedStateHandle
) : ScreenViewModel<SettingsScreenState, SettingsScreenAction>(
    SettingsScreenState(tabDraft = savedStateHandle.get<String>(TAB_DRAFT_KEY)?.let(BottomTabLayout::decode))
) {
    init {
        viewModelScope.launch {
            repository.mirror.collect { mirror ->
                updateState { it.copy(mirror = mirror, loading = false) }
            }
        }
        viewModelScope.launch {
            tabRepository.bottomTabs.collect { layout ->
                updateState { it.copy(tabs = layout, tabsLoading = false) }
            }
        }
        viewModelScope.launch {
            accentRepository.accent.collect { accent ->
                updateState { it.copy(accent = accent, accentLoading = false) }
            }
        }
    }

    override fun onAction(action: SettingsScreenAction) {
        when (action) {
            is SettingsScreenAction.SelectAccent -> selectAccent(action.accent)
            is SettingsScreenAction.SelectMirror -> selectMirror(action.mirror)
            SettingsScreenAction.EditTabs -> state.value.tabs?.let { updateTabDraft { it } }
            SettingsScreenAction.CancelTabChanges -> updateTabDraft { null }
            SettingsScreenAction.ResetTabs -> updateTabDraft { BottomTabLayout.Default }
            SettingsScreenAction.SaveTabs -> saveTabs()
            is SettingsScreenAction.MoveTab -> updateTabDraft { it.move(action.tab, action.direction) }
            is SettingsScreenAction.SetTabVisible -> updateTabDraft { it.setVisible(action.tab, action.visible) }
        }
    }

    private fun selectAccent(accent: AppAccent) {
        val current = state.value
        if (current.accent == null || current.accentSaving || current.accent == accent) return
        updateState { it.copy(accentSaving = true, accentSaveError = null) }
        viewModelScope.launch {
            when (val result = accentRepository.setAccent(accent)) {
                is Result.Success -> updateState { it.copy(accentSaving = false) }
                is Result.Failure -> updateState { it.copy(accentSaving = false, accentSaveError = result.error) }
            }
        }
    }

    private fun selectMirror(mirror: CatalogueMirror) {
        val current = state.value
        if (current.mirror == null || current.saving || current.mirror == mirror) return
        updateState { it.copy(saving = true, saveError = null) }
        viewModelScope.launch {
            when (val result = repository.setMirror(mirror)) {
                is Result.Success -> updateState { it.copy(mirror = mirror, saving = false) }
                is Result.Failure -> updateState { it.copy(saving = false, saveError = result.error) }
            }
        }
    }

    private fun updateTabDraft(transform: (BottomTabLayout) -> BottomTabLayout?) {
        val current = state.value
        if (current.tabsSaving) return
        val draft = transform(current.tabDraft ?: current.tabs ?: return)
        savedStateHandle[TAB_DRAFT_KEY] = draft?.encode()
        updateState { it.copy(tabDraft = draft, tabSaveError = null) }
    }

    private fun saveTabs() {
        val current = state.value
        val draft = current.tabDraft
        if (draft == null || current.tabsSaving) return
        if (current.tabs == draft) {
            updateTabDraft { null }
            return
        }
        updateState { it.copy(tabsSaving = true, tabSaveError = null) }
        viewModelScope.launch {
            when (val result = tabRepository.setBottomTabs(draft)) {
                is Result.Success -> {
                    savedStateHandle[TAB_DRAFT_KEY] = null
                    updateState { it.copy(tabsSaving = false, tabs = draft, tabDraft = null) }
                }

                is Result.Failure -> updateState { it.copy(tabsSaving = false, tabSaveError = result.error) }
            }
        }
    }

    private companion object {
        const val TAB_DRAFT_KEY = "bottom_tab_draft"
    }
}
