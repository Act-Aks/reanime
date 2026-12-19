package com.reanime.core.domain.model.navigation

import kotlinx.coroutines.flow.Flow

enum class BottomTab(val id: String, val canHide: Boolean = false) {
    HOME("home"),
    SEARCH("search", canHide = true),
    LIBRARY("library", canHide = true),
    SETTINGS("settings")
}

@ConsistentCopyVisibility
data class BottomTabLayout private constructor(val order: List<BottomTab>, private val hidden: Set<BottomTab>) {
    val visible: List<BottomTab> get() = order.filterNot(hidden::contains)

    fun isVisible(tab: BottomTab): Boolean = tab !in hidden

    fun setVisible(tab: BottomTab, visible: Boolean): BottomTabLayout {
        if (!tab.canHide) return this
        return copy(hidden = if (visible) hidden - tab else hidden + tab)
    }

    fun move(tab: BottomTab, direction: TabMove): BottomTabLayout {
        val from = order.indexOf(tab)
        val to = from + direction.offset
        if (to !in order.indices) return this
        val reordered = order.toMutableList()
        reordered.add(to, reordered.removeAt(from))
        return copy(order = reordered.toList())
    }

    fun encode(): String = order.joinToString(",") { if (isVisible(it)) it.id else "-${it.id}" }

    companion object {
        val Default = BottomTabLayout(BottomTab.entries, emptySet())

        fun decode(value: String?): BottomTabLayout {
            if (value.isNullOrBlank()) return Default
            val tabs = value.split(',').mapNotNull { entry ->
                BottomTab.entries.firstOrNull { it.id == entry.removePrefix("-") }?.let { tab ->
                    tab to (tab.canHide && entry.startsWith('-'))
                }
            }.distinctBy { (tab, _) -> tab }
            val savedOrder = tabs.map { (tab, _) -> tab }
            return BottomTabLayout(
                order = savedOrder + BottomTab.entries.filterNot(savedOrder::contains),
                hidden = tabs.filter { (_, hidden) -> hidden }.map { (tab, _) -> tab }.toSet()
            )
        }
    }
}

enum class TabMove(internal val offset: Int) { UP(-1), DOWN(1) }

interface BottomTabPreference {
    /** Null indicates a transient storage read error. */
    val bottomTabs: Flow<BottomTabLayout?>
}
