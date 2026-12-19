package com.reanime.feature.home.presentation

import androidx.lifecycle.ViewModelStore
import com.reanime.core.domain.model.catalogue.CatalogueMirror
import com.reanime.core.domain.model.catalogue.CatalogueMirrorPreference
import com.reanime.core.domain.result.Result
import com.reanime.feature.home.domain.CatalogueError
import com.reanime.feature.home.domain.CatalogueHome
import com.reanime.feature.home.domain.CatalogueRepository
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeScreenViewModelTest {
    private val store = ViewModelStore()
    private var nextId = 0
    private val home = CatalogueHome(persistentListOf())

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        store.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun `initial load publishes repository content`() = runTest {
        val viewModel = create()
        advanceUntilIdle()
        assertEquals(HomeCatalogueState.Content(home), viewModel.state.value.catalogue)
    }

    @Test
    fun `initial load waits for the stored mirror and switches when the preference changes`() = runTest {
        val preference = MutableStateFlow<CatalogueMirror?>(CatalogueMirror.BZ)
        val mirrors = mutableListOf<CatalogueMirror>()
        val viewModel = create(
            preference = preference,
            repository = repository { mirror, _ ->
                mirrors += mirror
                Result.Success(home)
            }
        )
        advanceUntilIdle()
        assertEquals(listOf(CatalogueMirror.BZ), mirrors)
        assertEquals(CatalogueMirror.BZ, viewModel.state.value.mirror)

        preference.value = CatalogueMirror.WTF
        advanceUntilIdle()
        assertEquals(listOf(CatalogueMirror.BZ, CatalogueMirror.WTF), mirrors)
        assertEquals(CatalogueMirror.WTF, viewModel.state.value.mirror)
    }

    @Test
    fun `source failures become actionable state`() = runTest {
        val viewModel = create(repository = repository { _, _ -> Result.Failure(CatalogueError.ACCESS_BLOCKED) })
        advanceUntilIdle()
        assertEquals(HomeCatalogueState.Error(CatalogueError.ACCESS_BLOCKED), viewModel.state.value.catalogue)
    }

    @Test
    fun `refresh bypasses repository cache`() = runTest {
        val refreshes = mutableListOf<Boolean>()
        val viewModel = create(
            repository = repository { _, refresh ->
                refreshes += refresh
                Result.Success(home)
            }
        )
        advanceUntilIdle()
        viewModel.onAction(HomeScreenAction.Refresh)
        advanceUntilIdle()
        assertEquals(listOf(false, true), refreshes)
    }

    @Test
    fun `older same-mirror request cannot replace a newer result even if cancellation is ignored`() = runTest {
        val firstResponse = CompletableDeferred<Result<CatalogueHome, CatalogueError>>()
        var requests = 0
        val viewModel = create(
            repository = repository { _, _ ->
                if (++requests == 1) {
                    withContext(NonCancellable) { firstResponse.await() }
                } else {
                    Result.Failure(CatalogueError.RATE_LIMITED)
                }
            }
        )
        runCurrent()
        viewModel.onAction(HomeScreenAction.Refresh)
        runCurrent()
        firstResponse.complete(Result.Success(home))
        advanceUntilIdle()
        assertEquals(HomeCatalogueState.Error(CatalogueError.RATE_LIMITED), viewModel.state.value.catalogue)
    }

    private fun create(
        preference: MutableStateFlow<CatalogueMirror?> = MutableStateFlow(CatalogueMirror.CZ),
        repository: CatalogueRepository = repository { _, _ -> Result.Success(home) }
    ): HomeScreenViewModel = HomeScreenViewModel(
        repository,
        object : CatalogueMirrorPreference {
            override val mirror = preference
        }
    ).also { store.put("vm-${nextId++}", it) }

    private fun repository(
        load: suspend (CatalogueMirror, Boolean) -> Result<CatalogueHome, CatalogueError>
    ): CatalogueRepository = object : CatalogueRepository {
        override suspend fun home(mirror: CatalogueMirror, refresh: Boolean): Result<CatalogueHome, CatalogueError> =
            load(mirror, refresh)
    }
}
