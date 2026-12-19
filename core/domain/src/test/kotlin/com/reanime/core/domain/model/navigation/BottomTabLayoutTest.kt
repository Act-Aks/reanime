package com.reanime.core.domain.model.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class BottomTabLayoutTest {
    @Test
    fun `a new installation starts with all tabs in default order`() {
        assertEquals(BottomTab.entries, BottomTabLayout.decode(null).visible)
    }

    @Test
    fun `hidden optional tabs keep their position across a storage round trip`() {
        val draft = BottomTabLayout.Default.move(BottomTab.SETTINGS, TabMove.UP)
            .setVisible(BottomTab.LIBRARY, false)
        val restored = BottomTabLayout.decode(draft.encode())

        assertEquals(draft, restored)
        assertEquals(listOf(BottomTab.HOME, BottomTab.SEARCH, BottomTab.SETTINGS), restored.visible)
        assertEquals(draft.order, restored.setVisible(BottomTab.LIBRARY, true).visible)
    }

    @Test
    fun `invalid saved entries cannot duplicate tabs or hide Home and Settings`() {
        val restored = BottomTabLayout.decode("-settings,-library,unknown,-home,library")

        assertEquals(listOf(BottomTab.SETTINGS, BottomTab.LIBRARY, BottomTab.HOME, BottomTab.SEARCH), restored.order)
        assertEquals(listOf(BottomTab.SETTINGS, BottomTab.HOME, BottomTab.SEARCH), restored.visible)
    }

    @Test
    fun `edits cannot move outside the list or hide a required tab`() {
        val edited = BottomTabLayout.Default.move(BottomTab.HOME, TabMove.UP)
            .move(BottomTab.SETTINGS, TabMove.DOWN)
            .setVisible(BottomTab.HOME, false)
            .setVisible(BottomTab.SETTINGS, false)

        assertEquals(BottomTabLayout.Default, edited)
    }
}
