package com.reanime.feature.details.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.reanime.feature.details.presentation.DetailsRoute
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

val detailsRouteSerializers = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(AnimeDetailsKey::class, AnimeDetailsKey.serializer())
    }
}

fun EntryProviderScope<NavKey>.detailsEntries(onBack: () -> Unit, invalidDestination: @Composable () -> Unit) {
    entry<AnimeDetailsKey> { key ->
        val request = key.requestOrNull()
        if (request == null) invalidDestination() else DetailsRoute(request, onBack)
    }
}
