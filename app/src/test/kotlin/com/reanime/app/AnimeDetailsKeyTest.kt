package com.reanime.app

import androidx.navigation3.runtime.NavKey
import com.reanime.app.navigation.About
import com.reanime.app.navigation.LibraryLanding
import com.reanime.app.navigation.SearchLanding
import com.reanime.app.navigation.appSavedStateConfiguration
import com.reanime.app.navigation.openFromHome
import com.reanime.app.navigation.popDestination
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.feature.details.domain.AnimeRequest
import com.reanime.feature.details.presentation.navigation.AnimeDetailsKey
import com.reanime.feature.home.presentation.navigation.HomeKey
import com.reanime.feature.settings.presentation.navigation.SettingsKey
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AnimeDetailsKeyTest {
    @Test
    fun `typed destination restores its anime and mirror identifiers`() {
        val key = AnimeDetailsKey("moon-garden-abc123", "BZ")
        val keys = listOf(HomeKey, SearchLanding, LibraryLanding, SettingsKey, About, key)
        val serializer = ListSerializer(PolymorphicSerializer(NavKey::class))
        val json = Json { serializersModule = appSavedStateConfiguration.serializersModule }
        val restored = json.decodeFromString(serializer, json.encodeToString(serializer, keys))
        assertEquals(keys, restored)
        assertEquals(
            AnimeRequest(key.animeId, CatalogueMirror.BZ),
            (restored.last() as AnimeDetailsKey).requestOrNull()
        )
    }

    @Test
    fun `unknown mirror cannot become an arbitrary network host`() {
        assertNull(AnimeDetailsKey("moon-garden-abc123", "evil.example").requestOrNull())
        assertNull(AnimeDetailsKey("../bad", "CZ").requestOrNull())
    }

    @Test
    fun `destinations distinguish both title and mirror`() {
        val first = AnimeDetailsKey("moon-garden-abc123", "CZ")
        assertNotEquals(first, first.copy(animeId = "another-show-123"))
        assertNotEquals(first, first.copy(mirrorName = "BZ"))
    }

    @Test
    fun `rapid opens do not duplicate an entry and back preserves home`() {
        val key = AnimeDetailsKey("moon-garden-abc123", "CZ")
        val stack = mutableListOf<NavKey>(HomeKey)
        stack.openFromHome(key)
        stack.openFromHome(key)
        assertEquals(listOf(HomeKey, key), stack)
        stack.popDestination()
        stack.popDestination()
        assertEquals(listOf(HomeKey), stack)
    }
}
