package com.far.rickandmortyexplorer.presentation.detail.viewmodel

import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Outcome
import com.far.rickandmortyexplorer.domain.usecase.GetCharacterDetailUseCase
import com.far.rickandmortyexplorer.domain.usecase.ObserveFavoriteIdsUseCase
import com.far.rickandmortyexplorer.domain.usecase.ToggleFavoriteUseCase
import com.far.rickandmortyexplorer.domain.usecase.character
import com.far.rickandmortyexplorer.presentation.MainDispatcherRule
import com.far.rickandmortyexplorer.presentation.collectEvents
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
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
class DetailViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val getDetail = mockk<GetCharacterDetailUseCase>()
    private val toggleFavorite = mockk<ToggleFavoriteUseCase>()
    private val observeFavoriteIds = mockk<ObserveFavoriteIdsUseCase>()
    private val favoriteIds = MutableStateFlow(emptySet<Int>())

    @Before
    fun setUp() {
        every { observeFavoriteIds() } returns favoriteIds
        coEvery { getDetail(1) } returns Outcome.Success(character())
    }

    @Test
    fun `GIVEN a character WHEN loading the detail THEN it is shown`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = viewModel()

            // WHEN
            load(viewModel)

            // THEN
            assertEquals(DetailViewState.Content.Loaded(character()), viewModel.state.value.content)
            assertEquals(1, viewModel.state.value.characterId)
        }

    @Test
    fun `GIVEN a loaded detail WHEN the screen starts again THEN nothing is reloaded`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = viewModel()
            load(viewModel)

            // WHEN
            load(viewModel)

            // THEN
            coVerify(exactly = 1) { getDetail(1) }
            verify(exactly = 1) { observeFavoriteIds() }
        }

    @Test
    fun `GIVEN a failed load WHEN retrying THEN the detail is shown`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            coEvery { getDetail(1) } returns Outcome.Failure(AppError.SERVER)
            val viewModel = viewModel()
            load(viewModel)
            assertEquals(DetailViewState.Content.Error(AppError.SERVER), viewModel.state.value.content)
            coEvery { getDetail(1) } returns Outcome.Success(character())

            // WHEN
            viewModel.onIntent(DetailViewIntent.Retry)
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(DetailViewState.Content.Loaded(character()), viewModel.state.value.content)
        }

    @Test
    fun `GIVEN a shown detail WHEN the favorites change THEN the heart follows`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = viewModel()
            load(viewModel)

            // WHEN
            favoriteIds.value = setOf(1)
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(true, viewModel.state.value.isFavorite)
        }

    @Test
    fun `GIVEN a failing favorite WHEN toggling THEN shows the error`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            coEvery { toggleFavorite(1) } returns Outcome.Failure(AppError.UNKNOWN)
            val viewModel = viewModel()
            val events = collectEvents(viewModel.events)
            load(viewModel)

            // WHEN
            viewModel.onIntent(DetailViewIntent.ToggleFavorite)
            testScheduler.advanceUntilIdle()

            // THEN
            assertEquals(listOf<DetailViewEvent>(DetailViewEvent.ShowFavoriteError), events)
        }

    @Test
    fun `GIVEN favorites failing to load WHEN opening THEN shows the error`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            every { observeFavoriteIds() } returns flow { throw IllegalStateException() }
            val viewModel = viewModel()
            val events = collectEvents(viewModel.events)

            // WHEN
            load(viewModel)

            // THEN
            assertEquals(listOf<DetailViewEvent>(DetailViewEvent.ShowFavoriteError), events)
        }

    @Test
    fun `GIVEN the detail WHEN going back THEN navigates back`() =
        runTest(mainDispatcher.dispatcher) {
            // GIVEN
            val viewModel = viewModel()
            val events = collectEvents(viewModel.events)

            // WHEN
            viewModel.onIntent(DetailViewIntent.GoBack)

            // THEN
            assertEquals(listOf<DetailViewEvent>(DetailViewEvent.NavigateBack), events)
        }

    private fun viewModel() = DetailViewModel(getDetail, toggleFavorite, observeFavoriteIds)

    private fun TestScope.load(viewModel: DetailViewModel) {
        viewModel.onIntent(DetailViewIntent.LoadDetail(1))
        testScheduler.advanceUntilIdle()
    }
}
