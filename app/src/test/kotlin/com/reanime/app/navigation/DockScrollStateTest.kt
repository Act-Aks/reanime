package com.reanime.app.navigation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DockScrollStateTest {
    @Test
    fun `upward content drag compacts and downward drag restores labels at the top edge`() {
        val dock = DockScrollState(thresholdPx = 24f)

        assertEquals(Offset.Zero, dock.onPostScroll(Offset(0f, -16f), Offset.Zero, NestedScrollSource.UserInput))
        assertFalse(dock.compact)
        dock.onPostScroll(Offset(0f, -12f), Offset.Zero, NestedScrollSource.UserInput)
        assertTrue(dock.compact)

        dock.onPostScroll(Offset.Zero, Offset(0f, 26f), NestedScrollSource.UserInput)
        assertFalse(dock.compact)
    }

    @Test
    fun `horizontal gestures, flings, and upward overscroll cannot collapse the dock`() {
        val dock = DockScrollState(thresholdPx = 24f)

        dock.onPostScroll(Offset(90f, -30f), Offset.Zero, NestedScrollSource.UserInput)
        dock.onPostScroll(Offset(0f, -90f), Offset.Zero, NestedScrollSource.SideEffect)
        dock.onPostScroll(Offset.Zero, Offset(0f, -90f), NestedScrollSource.UserInput)

        assertFalse(dock.compact)
    }
}
