package com.reanime.feature.settings.presentation

import com.reanime.core.domain.model.appearance.AppAccent
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.model.navigation.BottomTab
import com.reanime.core.domain.model.navigation.TabMove
import com.reanime.core.screen.ScreenAction

internal sealed interface SettingsScreenAction : ScreenAction {
    data class SelectAccent(val accent: AppAccent) : SettingsScreenAction
    data class SelectMirror(val mirror: CatalogueMirror) : SettingsScreenAction
    data object EditTabs : SettingsScreenAction
    data object CancelTabChanges : SettingsScreenAction
    data object ResetTabs : SettingsScreenAction
    data object SaveTabs : SettingsScreenAction
    data class MoveTab(val tab: BottomTab, val direction: TabMove) : SettingsScreenAction
    data class SetTabVisible(val tab: BottomTab, val visible: Boolean) : SettingsScreenAction
}
