package com.reanime.app.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import com.reanime.feature.details.presentation.navigation.detailsRouteSerializers
import com.reanime.feature.home.presentation.navigation.homeRouteSerializers
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

internal val appRouteSerializers = SerializersModule {
    include(homeRouteSerializers)
    include(detailsRouteSerializers)
    polymorphic(NavKey::class) {
        subclass(About::class, About.serializer())
    }
}

internal val appSavedStateConfiguration = SavedStateConfiguration {
    serializersModule = appRouteSerializers
}
