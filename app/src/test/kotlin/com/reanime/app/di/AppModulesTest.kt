package com.reanime.app.di

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.reanime.core.domain.model.catalogue.AnimeSummary
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.model.catalogue.CatalogueMirrorPreference
import com.reanime.core.domain.result.Result
import com.reanime.core.network.NetworkClient
import com.reanime.core.network.di.artworkClientQualifier
import com.reanime.feature.details.domain.AnimeRequest
import com.reanime.feature.details.presentation.DetailsContentState
import com.reanime.feature.details.presentation.DetailsScreenViewModel
import com.reanime.feature.details.presentation.EpisodesContentState
import com.reanime.feature.home.domain.CatalogueHome
import com.reanime.feature.home.domain.CatalogueSection
import com.reanime.feature.home.domain.CatalogueSectionKind
import com.reanime.feature.home.presentation.HomeCatalogueState
import com.reanime.feature.home.presentation.HomeScreenViewModel
import io.ktor.client.HttpClient
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module

@OptIn(ExperimentalCoroutinesApi::class)
class AppModulesTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `production repository and ViewModel bindings resolve without live network access`() = runTest {
        val home = CatalogueHome(
            persistentListOf(
                CatalogueSection(
                    CatalogueSectionKind.LATEST_EPISODES,
                    persistentListOf(AnimeSummary("test-123", "Test", null))
                )
            )
        )
        var transportResolutions = 0
        val application = koinApplication {
            allowOverride(true)
            modules(appModules("ReAnime-test"))
            modules(
                module {
                    single<CatalogueMirrorPreference> {
                        object : CatalogueMirrorPreference {
                            override val mirror = flowOf(CatalogueMirror.CZ)
                        }
                    }
                    single<NetworkClient> {
                        transportResolutions++
                        NetworkClient { Result.Success(HOME_HTML) }
                    }
                }
            )
        }
        val store = ViewModelStore()
        try {
            application.createEagerInstances()
            assertEquals(0, transportResolutions)
            application.koin.get<HttpClient>(artworkClientQualifier)
            assertEquals(0, transportResolutions)
            val viewModel = application.koin.get<HomeScreenViewModel>()
            store.put("home", viewModel)
            val loaded = viewModel.state.first { it.catalogue !is HomeCatalogueState.Loading }

            assertEquals(HomeCatalogueState.Content(home), loaded.catalogue)
            assertEquals(1, transportResolutions)
        } finally {
            store.clear()
            application.close()
        }
    }

    private companion object {
        const val HOME_HTML = "<main><section><h2>Latest Episodes</h2>" +
            "<a href='/anime/test-123'><h3>Test</h3></a></section></main>"
    }

    @Test
    fun `details DI forwards independent route parameters through repositories to fake transport`() = runTest {
        val requests = mutableListOf<String>()
        val application = koinApplication {
            allowOverride(true)
            modules(appModules("ReAnime-test"))
            modules(
                module {
                    factory { SavedStateHandle() }
                    single<NetworkClient> {
                        NetworkClient { url ->
                            requests += url
                            Result.Success(detailsHtml(url))
                        }
                    }
                }
            )
        }
        val store = ViewModelStore()
        try {
            application.createEagerInstances()
            assertTrue(requests.isEmpty())
            val firstRequest = AnimeRequest("moon-garden-abc123", CatalogueMirror.CZ)
            val secondRequest = AnimeRequest("another-show-123", CatalogueMirror.BZ)
            val first = application.koin.get<DetailsScreenViewModel> { parametersOf(firstRequest) }
            val second = application.koin.get<DetailsScreenViewModel> { parametersOf(secondRequest) }
            store.put("first", first)
            store.put("second", second)
            val loadedFirst = first.state.first { !it.isLoading }
            val loadedSecond = second.state.first { !it.isLoading }
            assertEquals(firstRequest.animeId, (loadedFirst.details as DetailsContentState.Content).data.anime.id)
            assertEquals(secondRequest.animeId, (loadedSecond.details as DetailsContentState.Content).data.anime.id)
            assertEquals(0, (loadedFirst.episodes as EpisodesContentState.Content).data.episodes.size)
            assertEquals(
                setOf(
                    "https://reanime.cz/anime/moon-garden-abc123",
                    "https://reanime.cz/watch/moon-garden-abc123?ep=1",
                    "https://reanime.bz/anime/another-show-123",
                    "https://reanime.bz/watch/another-show-123?ep=1"
                ),
                requests.toSet()
            )
        } finally {
            store.clear()
            application.close()
        }
    }

    private fun detailsHtml(url: String): String {
        val id = url.substringAfterLast('/').substringBefore('?')
        val canonical = "<link rel='canonical' href='$url'>"
        return if (url.contains("/anime/")) {
            "$canonical<main><div><div><h1 data-anime-title>$id</h1></div><p>Synopsis</p></div></main>"
        } else {
            "$canonical<main><div><h2>Episodes</h2><span>0</span></div></main>"
        }
    }
}
