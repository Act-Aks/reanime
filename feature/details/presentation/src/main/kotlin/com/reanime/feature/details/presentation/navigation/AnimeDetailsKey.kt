package com.reanime.feature.details.presentation.navigation

import androidx.navigation3.runtime.NavKey
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.model.catalogue.isCatalogueAnimeId
import com.reanime.feature.details.domain.AnimeRequest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("com.reanime.app.AnimeDetailsKey")
data class AnimeDetailsKey(val animeId: String, val mirrorName: String) : NavKey {
    fun requestOrNull(): AnimeRequest? {
        val mirror = CatalogueMirror.entries.firstOrNull { it.name == mirrorName }
        return if (mirror != null && isCatalogueAnimeId(animeId)) AnimeRequest(animeId, mirror) else null
    }
}
