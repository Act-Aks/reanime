package com.reanime.core.domain.model.appearance

import kotlinx.coroutines.flow.Flow

enum class AppAccent(val id: String) {
    LAVENDER("lavender"),
    BLUE("blue"),
    TEAL("teal"),
    ROSE("rose"),
    AMBER("amber");

    companion object {
        val Default = LAVENDER

        fun decode(id: String?): AppAccent = entries.firstOrNull { it.id == id } ?: Default
    }
}

interface AccentPreference {
    val accent: Flow<AppAccent?>
}
