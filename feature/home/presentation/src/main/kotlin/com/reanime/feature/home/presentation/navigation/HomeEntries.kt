package com.reanime.feature.home.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.feature.home.presentation.HomeRoute
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

val homeRouteSerializers = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(HomeKey::class, HomeKey.serializer())
    }
}

fun EntryProviderScope<NavKey>.homeEntries(onAbout: () -> Unit, onAnimeSelected: (String, CatalogueMirror) -> Unit) {
    entry<HomeKey> { HomeRoute(onAbout, onAnimeSelected) }
}
