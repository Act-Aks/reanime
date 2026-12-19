package com.reanime.app.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import com.reanime.feature.details.presentation.navigation.detailsRouteSerializers
import com.reanime.feature.home.presentation.navigation.homeRouteSerializers
import com.reanime.feature.settings.presentation.navigation.settingsRouteSerializers
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

internal val appRouteSerializers = SerializersModule {
    include(homeRouteSerializers)
    include(detailsRouteSerializers)
    include(settingsRouteSerializers)
    polymorphic(NavKey::class) {
        subclass(About::class, About.serializer())
        subclass(SearchLanding::class, SearchLanding.serializer())
        subclass(LibraryLanding::class, LibraryLanding.serializer())
    }
}

internal val appSavedStateConfiguration = SavedStateConfiguration {
    serializersModule = appRouteSerializers
}
