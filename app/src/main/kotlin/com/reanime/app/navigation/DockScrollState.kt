package com.reanime.app.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import kotlin.math.abs

internal class DockScrollState(private val thresholdPx: Float) : NestedScrollConnection {
    var compact by mutableStateOf(false)
        private set

    private var travel = 0f

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        val gesture = consumed + available
        if (source != NestedScrollSource.UserInput || abs(gesture.y) <= abs(gesture.x)) return Offset.Zero

        // Only collapse when content moves. A downward swipe can still reveal labels at the top edge.
        val delta = if (compact) gesture.y else consumed.y
        val towardChange = if (compact) delta else -delta
        travel = if (towardChange < 0f) 0f else travel + towardChange
        if (travel >= thresholdPx) {
            compact = !compact
            travel = 0f
        }
        return Offset.Zero
    }
}
