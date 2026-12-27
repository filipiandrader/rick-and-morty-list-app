package com.far.rickandmortyexplorer.presentation.favorites.viewmodel

import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Character
import com.far.rickandmortyexplorer.domain.model.CharacterLayout
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.usecase.GetCharacterLayoutUseCase
import com.far.rickandmortyexplorer.domain.usecase.ObserveFavoritesUseCase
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
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val observeFavorites = mockk<ObserveFavoritesUseCase>()
    private val toggleFavorite = mockk<ToggleFavoriteUseCase>()
    private val getLayout = mockk<GetCharacterLayoutUseCase>()
    private val saveLayout = mockk<SaveCharacterLayoutUseCase>()
    private val favorites = MutableStateFlow(listOf<Character>(character()))

    @Before
    fun setUp() {
        every { observeFavorites() } returns favorites
        every { getLayout() } returns CharacterLayout.GRID
        justRun { saveLayout(any()) }
    }

    @Test
    fun `GIVEN a saved list layout WHEN creating THEN the state uses it`() {
        // GIVEN
        every { getLayout() } returns CharacterLayout.LIST

        // WHEN
        val viewModel = viewModel()

        // THEN
        assertEquals(CharacterLayout.LIST, viewModel.state.value.layout)
    }

    @Test
    fun `GIVEN favorites WHEN loading THEN they are shown`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = viewModel()

            // WHEN
            load(viewModel)

            // THEN
            assertEquals(FavoritesViewState.Content.Loaded(listOf(character())), viewModel.state.value.content)
        }

    @Test
    fun `GIVEN shown favorites WHEN the last one is removed THEN the content is empty`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = viewModel()
            load(viewModel)

            // WHEN
            favorites.value = emptyList()
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(FavoritesViewState.Content.Empty, viewModel.state.value.content)
        }

    @Test
    fun `GIVEN shown favorites WHEN the screen starts again THEN there is no loading again`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = viewModel()
            load(viewModel)
            every { getLayout() } returns CharacterLayout.LIST

            // WHEN
            viewModel.onIntent(FavoritesViewIntent.LoadFavorites)

            // THEN
            assertEquals(FavoritesViewState.Content.Loaded(listOf(character())), viewModel.state.value.content)
            assertEquals(CharacterLayout.LIST, viewModel.state.value.layout)
            verify(exactly = 1) { observeFavorites() }
        }

    @Test
    fun `GIVEN a failed load WHEN retrying THEN favorites are shown`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            every { observeFavorites() } returns flow { throw IllegalStateException() }
            val viewModel = viewModel()
            load(viewModel)
            assertEquals(FavoritesViewState.Content.Error(AppError.UNKNOWN), viewModel.state.value.content)
            every { observeFavorites() } returns favorites

            // WHEN
            viewModel.onIntent(FavoritesViewIntent.Retry)
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(FavoritesViewState.Content.Loaded(listOf(character())), viewModel.state.value.content)
        }

    @Test
    fun `GIVEN a failing removal WHEN removing a favorite THEN shows the error`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            coEvery { toggleFavorite(1) } returns Outcome.Failure(AppError.UNKNOWN)
            val viewModel = viewModel()
            val events = collectEvents(viewModel.events)

            // WHEN
            viewModel.onIntent(FavoritesViewIntent.RemoveFavorite(1))
            testScheduler.advanceUntilIdle()

            // THEN
            coVerify(exactly = 1) { toggleFavorite(1) }
            assertEquals(listOf<FavoritesViewEvent>(FavoritesViewEvent.ShowFavoriteError), events)
        }

    @Test
    fun `GIVEN the screen WHEN opening a character and going back THEN sends navigation events`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = viewModel()
            val events = collectEvents(viewModel.events)

            // WHEN
            viewModel.onIntent(FavoritesViewIntent.OpenCharacter(7))
            viewModel.onIntent(FavoritesViewIntent.GoBack)

            // THEN
            assertEquals(
                listOf(FavoritesViewEvent.NavigateToDetail(7), FavoritesViewEvent.NavigateBack),
                events,
            )
        }

    @Test
    fun `GIVEN the grid layout WHEN toggling THEN the list layout is shown and saved`() {
        // GIVEN
        val viewModel = viewModel()

        // WHEN
        viewModel.onIntent(FavoritesViewIntent.ToggleLayout)

        // THEN
        assertEquals(CharacterLayout.LIST, viewModel.state.value.layout)
        verify(exactly = 1) { saveLayout(CharacterLayout.LIST) }
    }

    private fun viewModel() =
        FavoritesViewModel(observeFavorites, toggleFavorite, getLayout, saveLayout)

    private fun TestScope.load(viewModel: FavoritesViewModel) {
        viewModel.onIntent(FavoritesViewIntent.LoadFavorites)
        testScheduler.advanceUntilIdle()
    }
}
