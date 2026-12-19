package com.reanime.core.domain.model.catalogue

enum class CatalogueMirror { CZ, BZ, WTF }

data class AnimeSummary(val id: String, val title: String, val posterUrl: String?)

fun isCatalogueAnimeId(value: String): Boolean = value.length <= MAX_ID_LENGTH && catalogueAnimeId.matches(value)

private val catalogueAnimeId = Regex("[a-z0-9]+(?:-[a-z0-9]+)*")
private const val MAX_ID_LENGTH = 200
