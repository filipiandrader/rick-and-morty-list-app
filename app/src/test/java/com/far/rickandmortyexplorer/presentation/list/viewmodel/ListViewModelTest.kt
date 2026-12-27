package com.far.rickandmortyexplorer.presentation.list.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.CharacterFilter
import com.far.rickandmortyexplorer.domain.model.CharacterLayout
import com.far.rickandmortyexplorer.domain.model.CharacterPage
import com.far.rickandmortyexplorer.domain.model.CharacterStatus
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.usecase.GetCharacterLayoutUseCase
import com.far.rickandmortyexplorer.domain.usecase.GetCharactersUseCase
import com.far.rickandmortyexplorer.domain.usecase.ObserveFavoriteIdsUseCase
import com.far.rickandmortyexplorer.domain.usecase.SaveCharacterLayoutUseCase
import com.far.rickandmortyexplorer.domain.usecase.ToggleFavoriteUseCase
import com.far.rickandmortyexplorer.domain.usecase.character
import com.far.rickandmortyexplorer.presentation.MainDispatcherRule
import com.far.rickandmortyexplorer.presentation.collectEvents
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val getCharacters = mockk<GetCharactersUseCase>()
    private val toggleFavorite = mockk<ToggleFavoriteUseCase>()
    private val observeFavoriteIds = mockk<ObserveFavoriteIdsUseCase>()
    private val getLayout = mockk<GetCharacterLayoutUseCase>()
    private val saveLayout = mockk<SaveCharacterLayoutUseCase>()
    private val favoriteIds = MutableStateFlow(emptySet<Int>())

    @Before
    fun setUp() {
        every { observeFavoriteIds() } returns favoriteIds
        every { getLayout() } returns CharacterLayout.GRID
        justRun { saveLayout(any()) }
        givenPage(1, nextPage = 2)
    }

    @Test
    fun `GIVEN saved search and layout WHEN creating THEN the state restores them`() {
        // GIVEN
        every { getLayout() } returns CharacterLayout.LIST
        val handle = SavedStateHandle(mapOf("query" to "rick", "status" to "DEAD"))

        // WHEN
        val viewModel = viewModel(handle)

        // THEN
        assertEquals("rick", viewModel.state.value.query)
        assertEquals(CharacterStatus.DEAD, viewModel.state.value.selectedStatus)
        assertEquals(CharacterLayout.LIST, viewModel.state.value.layout)
    }

    @Test
    fun `GIVEN a new screen WHEN loading the first page THEN characters and favorites are shown`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            favoriteIds.value = setOf(1)
            val viewModel = viewModel()

            // WHEN
            viewModel.onIntent(ListViewIntent.LoadFirstPage)
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(loaded(listOf(1), ListViewState.Pagination.HasMore(2)), viewModel.state.value.content)
            assertEquals(setOf(1), viewModel.state.value.favoriteIds)
        }

    @Test
    fun `GIVEN a loaded list WHEN the screen starts again THEN nothing is reloaded`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = loadedViewModel()

            // WHEN
            viewModel.onIntent(ListViewIntent.LoadFirstPage)
            testScheduler.advanceUntilIdle()

            // THEN
            coVerify(exactly = 1) { getCharacters(1, any()) }
            verify(exactly = 1) { observeFavoriteIds() }
        }

    @Test
    fun `GIVEN a layout changed elsewhere WHEN the screen starts again THEN it is applied`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = loadedViewModel()
            every { getLayout() } returns CharacterLayout.LIST

            // WHEN
            viewModel.onIntent(ListViewIntent.LoadFirstPage)

            // THEN
            assertEquals(CharacterLayout.LIST, viewModel.state.value.layout)
        }

    @Test
    fun `GIVEN no results WHEN loading THEN the content is empty`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            coEvery { getCharacters(1, any()) } returns
                Outcome.Success(CharacterPage(emptyList(), nextPage = null))
            val viewModel = viewModel()

            // WHEN
            viewModel.onIntent(ListViewIntent.LoadFirstPage)
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(ListViewState.Content.Empty, viewModel.state.value.content)
        }

    @Test
    fun `GIVEN a failed load WHEN retrying THEN the list is loaded`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            coEvery { getCharacters(1, any()) } returns Outcome.Failure(AppError.SERVER)
            val viewModel = loadedViewModel()
            assertEquals(ListViewState.Content.Error(AppError.SERVER), viewModel.state.value.content)
            givenPage(1, nextPage = null)

            // WHEN
            viewModel.onIntent(ListViewIntent.Retry)
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(loaded(listOf(1), ListViewState.Pagination.EndReached), viewModel.state.value.content)
        }

    @Test
    fun `GIVEN a new query WHEN typing THEN searches only after the debounce`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val handle = SavedStateHandle()
            val viewModel = viewModel(handle)

            // WHEN
            viewModel.onIntent(ListViewIntent.ChangeQuery("ri"))
            testScheduler.advanceTimeBy(200)
            viewModel.onIntent(ListViewIntent.ChangeQuery("rick"))
            testScheduler.advanceUntilIdle()

            // THEN
            coVerify(exactly = 1) { getCharacters(any(), any()) }
            coVerify { getCharacters(1, CharacterFilter(name = "rick")) }
            assertEquals("rick", handle.get<String>("query"))
        }

    @Test
    fun `GIVEN a status WHEN selecting it twice THEN searches once`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val handle = SavedStateHandle()
            val viewModel = viewModel(handle)

            // WHEN
            viewModel.onIntent(ListViewIntent.SelectStatus(CharacterStatus.ALIVE))
            testScheduler.advanceUntilIdle()
            viewModel.onIntent(ListViewIntent.SelectStatus(CharacterStatus.ALIVE))
            testScheduler.advanceUntilIdle()

            // THEN
            coVerify(exactly = 1) { getCharacters(1, CharacterFilter(status = CharacterStatus.ALIVE)) }
            assertEquals("ALIVE", handle.get<String>("status"))
        }

    @Test
    fun `GIVEN more pages WHEN loading the next one THEN new characters are appended`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = loadedViewModel()
            givenPage(2, nextPage = null, ids = listOf(1, 2))

            // WHEN
            viewModel.onIntent(ListViewIntent.LoadNextPage)
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(loaded(listOf(1, 2), ListViewState.Pagination.EndReached), viewModel.state.value.content)
        }

    @Test
    fun `GIVEN a page being loaded WHEN asking again THEN it is requested once`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = loadedViewModel()
            givenPage(2, nextPage = null)

            // WHEN
            viewModel.onIntent(ListViewIntent.LoadNextPage)
            viewModel.onIntent(ListViewIntent.LoadNextPage)
            testScheduler.advanceUntilIdle()

            // THEN
            coVerify(exactly = 1) { getCharacters(2, any()) }
        }

    @Test
    fun `GIVEN a failed next page WHEN retrying THEN the same page is loaded`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = loadedViewModel()
            coEvery { getCharacters(2, any()) } returns Outcome.Failure(AppError.NO_CONNECTION)
            viewModel.onIntent(ListViewIntent.LoadNextPage)
            testScheduler.advanceUntilIdle()
            assertEquals(
                loaded(listOf(1), ListViewState.Pagination.Error(AppError.NO_CONNECTION, 2)),
                viewModel.state.value.content,
            )
            givenPage(2, nextPage = 3, ids = listOf(2))

            // WHEN
            viewModel.onIntent(ListViewIntent.RetryNextPage)
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(loaded(listOf(1, 2), ListViewState.Pagination.HasMore(3)), viewModel.state.value.content)
        }

    @Test
    fun `GIVEN a character WHEN opening it THEN navigates to the detail`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = viewModel()
            val events = collectEvents(viewModel.events)

            // WHEN
            viewModel.onIntent(ListViewIntent.OpenCharacter(7))

            // THEN
            assertEquals(listOf<ListViewEvent>(ListViewEvent.NavigateToDetail(7)), events)
        }

    @Test
    fun `GIVEN the list WHEN opening favorites THEN navigates to favorites`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = viewModel()
            val events = collectEvents(viewModel.events)

            // WHEN
            viewModel.onIntent(ListViewIntent.OpenFavorites)

            // THEN
            assertEquals(listOf<ListViewEvent>(ListViewEvent.NavigateToFavorites), events)
        }

    @Test
    fun `GIVEN a failing favorite WHEN toggling THEN shows the error`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            coEvery { toggleFavorite(1) } returns Outcome.Failure(AppError.UNKNOWN)
            val viewModel = viewModel()
            val events = collectEvents(viewModel.events)

            // WHEN
            viewModel.onIntent(ListViewIntent.ToggleFavorite(1))
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(listOf<ListViewEvent>(ListViewEvent.ShowFavoriteError), events)
        }

    @Test
    fun `GIVEN a working favorite WHEN toggling THEN no error is shown`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            coEvery { toggleFavorite(1) } returns Outcome.Success(Unit)
            val viewModel = viewModel()
            val events = collectEvents(viewModel.events)

            // WHEN
            viewModel.onIntent(ListViewIntent.ToggleFavorite(1))
            testScheduler.advanceUntilIdle()

            // THEN
            coVerify(exactly = 1) { toggleFavorite(1) }
            assertTrue(events.isEmpty())
        }

    @Test
    fun `GIVEN favorites failing to load WHEN starting THEN shows the error`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            every { observeFavoriteIds() } returns flow { throw IllegalStateException() }
            val viewModel = viewModel()
            val events = collectEvents(viewModel.events)

            // WHEN
            viewModel.onIntent(ListViewIntent.LoadFirstPage)
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(listOf<ListViewEvent>(ListViewEvent.ShowFavoriteError), events)
        }

    @Test
    fun `GIVEN the grid layout WHEN toggling THEN the list layout is shown and saved`() {
        // GIVEN
        val viewModel = viewModel()

        // WHEN
        viewModel.onIntent(ListViewIntent.ToggleLayout)

        // THEN
        assertEquals(CharacterLayout.LIST, viewModel.state.value.layout)
        verify(exactly = 1) { saveLayout(CharacterLayout.LIST) }
    }

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()) =
        ListViewModel(handle, getCharacters, toggleFavorite, observeFavoriteIds, getLayout, saveLayout)

    private fun kotlinx.coroutines.test.TestScope.loadedViewModel() = viewModel().also {
        it.onIntent(ListViewIntent.LoadFirstPage)
        testScheduler.advanceUntilIdle()
    }

    private fun givenPage(page: Int, nextPage: Int?, ids: List<Int> = listOf(1)) {
        coEvery { getCharacters(page, any()) } returns
            Outcome.Success(CharacterPage(ids.map { character(it) }, nextPage))
    }

    private fun loaded(ids: List<Int>, pagination: ListViewState.Pagination) =
        ListViewState.Content.Loaded(ids.map { character(it) }, pagination, isOffline = false)
}
