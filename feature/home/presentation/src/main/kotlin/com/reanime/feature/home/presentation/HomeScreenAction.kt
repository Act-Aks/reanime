package com.reanime.feature.home.presentation

import com.reanime.core.screen.ScreenAction

sealed interface HomeScreenAction : ScreenAction {
    data object Refresh : HomeScreenAction
    data object Retry : HomeScreenAction
}
