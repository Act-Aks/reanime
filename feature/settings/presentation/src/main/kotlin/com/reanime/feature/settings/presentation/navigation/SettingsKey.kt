package com.reanime.feature.settings.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.reanime.feature.settings.presentation.SettingsRoute
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
data object SettingsKey : NavKey

val settingsRouteSerializers = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(SettingsKey::class, SettingsKey.serializer())
    }
}

fun EntryProviderScope<NavKey>.settingsEntries(onAbout: () -> Unit) {
    entry<SettingsKey> { SettingsRoute(onAbout) }
}
