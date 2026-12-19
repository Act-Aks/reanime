package com.reanime.feature.settings.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.model.navigation.BottomTab
import com.reanime.core.domain.model.navigation.BottomTabLayout
import com.reanime.core.domain.model.navigation.TabMove
import com.reanime.core.domain.result.Result
import com.reanime.feature.settings.domain.BottomTabSettingsRepository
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
    val saveError: SettingsError? = null,
    val tabs: BottomTabLayout? = null,
    val tabsLoading: Boolean = true,
    val tabDraft: BottomTabLayout? = null,
    val tabsSaving: Boolean = false,
    val tabSaveError: SettingsError? = null
)

internal sealed interface SettingsScreenAction {
    data class SelectMirror(val mirror: CatalogueMirror) : SettingsScreenAction
    data object EditTabs : SettingsScreenAction
    data object CancelTabChanges : SettingsScreenAction
    data object ResetTabs : SettingsScreenAction
    data object SaveTabs : SettingsScreenAction
    data class MoveTab(val tab: BottomTab, val direction: TabMove) : SettingsScreenAction
    data class SetTabVisible(val tab: BottomTab, val visible: Boolean) : SettingsScreenAction
}

internal class SettingsScreenViewModel(
    private val repository: CatalogueSettingsRepository,
    private val tabRepository: BottomTabSettingsRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val mutableState = MutableStateFlow(
        SettingsScreenState(tabDraft = savedStateHandle.get<String>(TAB_DRAFT_KEY)?.let(BottomTabLayout::decode))
    )
    val state = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.mirror.collect { mirror ->
                mutableState.update { it.copy(mirror = mirror, loading = false) }
            }
        }
        viewModelScope.launch {
            tabRepository.bottomTabs.collect { layout ->
                mutableState.update { it.copy(tabs = layout, tabsLoading = false) }
            }
        }
    }

    fun onAction(action: SettingsScreenAction) {
        when (action) {
            is SettingsScreenAction.SelectMirror -> selectMirror(action.mirror)
            SettingsScreenAction.EditTabs -> state.value.tabs?.let { updateTabDraft { it } }
            SettingsScreenAction.CancelTabChanges -> updateTabDraft { null }
            SettingsScreenAction.ResetTabs -> updateTabDraft { BottomTabLayout.Default }
            SettingsScreenAction.SaveTabs -> saveTabs()
            is SettingsScreenAction.MoveTab -> updateTabDraft { it.move(action.tab, action.direction) }
            is SettingsScreenAction.SetTabVisible -> updateTabDraft { it.setVisible(action.tab, action.visible) }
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

    private fun updateTabDraft(transform: (BottomTabLayout) -> BottomTabLayout?) {
        val current = state.value
        if (current.tabsSaving) return
        val draft = transform(current.tabDraft ?: current.tabs ?: return)
        savedStateHandle[TAB_DRAFT_KEY] = draft?.encode()
        mutableState.update { it.copy(tabDraft = draft, tabSaveError = null) }
    }

    private fun saveTabs() {
        val current = state.value
        val draft = current.tabDraft
        if (draft == null || current.tabsSaving) return
        if (current.tabs == draft) {
            updateTabDraft { null }
            return
        }
        mutableState.update { it.copy(tabsSaving = true, tabSaveError = null) }
        viewModelScope.launch {
            when (val result = tabRepository.setBottomTabs(draft)) {
                is Result.Success -> {
                    savedStateHandle[TAB_DRAFT_KEY] = null
                    mutableState.update { it.copy(tabsSaving = false, tabs = draft, tabDraft = null) }
                }

                is Result.Failure -> mutableState.update { it.copy(tabsSaving = false, tabSaveError = result.error) }
            }
        }
    }

    private companion object {
        const val TAB_DRAFT_KEY = "bottom_tab_draft"
    }
}
