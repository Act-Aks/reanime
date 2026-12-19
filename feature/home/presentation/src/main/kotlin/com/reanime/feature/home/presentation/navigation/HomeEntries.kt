package com.reanime.feature.home.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.reanime.core.domain.model.catalogue.AnimeSummary
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.feature.home.presentation.HomeRoute
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

val homeRouteSerializers = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(HomeKey::class, HomeKey.serializer())
    }
}

fun EntryProviderScope<NavKey>.homeEntries(
    onAnimeSelected: (String, CatalogueMirror) -> Unit,
    preview: @Composable (AnimeSummary, CatalogueMirror, () -> Unit) -> Unit
) {
    entry<HomeKey> { HomeRoute(onAnimeSelected, preview) }
}
