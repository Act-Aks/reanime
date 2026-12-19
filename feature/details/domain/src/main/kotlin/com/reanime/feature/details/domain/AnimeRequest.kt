package com.reanime.feature.details.domain

import com.reanime.core.domain.model.catalogue.CatalogueMirror

data class AnimeRequest(val animeId: String, val mirror: CatalogueMirror)
