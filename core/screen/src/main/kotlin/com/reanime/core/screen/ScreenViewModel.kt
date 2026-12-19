package com.reanime.core.screen

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.updateAndGet

abstract class ScreenViewModel<S : ScreenState, A : ScreenAction>(initialState: S) : ViewModel() {
    private val mutableState = MutableStateFlow(initialState)

    val state: StateFlow<S> = mutableState.asStateFlow()

    /** Applies a pure state transition and returns the committed state. The transform may be retried. */
    protected fun updateState(transform: (S) -> S): S = mutableState.updateAndGet(transform)

    abstract fun onAction(action: A)
}
