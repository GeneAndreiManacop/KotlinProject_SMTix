package com.ticketeasy.app.ui.viewmodel

import com.ticketeasy.app.data.model.MovieStatus
import com.ticketeasy.app.data.repository.MovieRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MoviesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: MovieRepository
    private lateinit var viewModel: MoviesViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = MovieRepository(null, testDispatcher)
        viewModel = MoviesViewModel(repository, null)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state loads all movies`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(4, state.movies.size)
        assertEquals(4, state.filteredMovies.size)
    }

    @Test
    fun `search by title filters correctly`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onSearchQueryChange("Moana")
        val state = viewModel.uiState.value
        assertEquals(1, state.filteredMovies.size)
        assertEquals("Moana", state.filteredMovies.first().title)
    }

    @Test
    fun `filter by status filters correctly`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.toggleStatusFilter(MovieStatus.NOW_SHOWING)
        val state = viewModel.uiState.value
        assertTrue(state.filteredMovies.all { it.status == MovieStatus.NOW_SHOWING })
    }

    @Test
    fun `filter by genre filters correctly`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.toggleGenreFilter("Horror")
        val state = viewModel.uiState.value
        assertTrue(state.filteredMovies.all { it.genres.contains("Horror") })
        assertEquals("Backrooms", state.filteredMovies.first().title)
    }

    @Test
    fun `filter by cinema filters correctly`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.toggleCinemaFilter(1)
        val state = viewModel.uiState.value
        assertTrue(state.filteredMovies.all { it.cinemaNumbers.contains(1) })
    }

    @Test
    fun `combined filters work correctly`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.toggleStatusFilter(MovieStatus.NOW_SHOWING)
        viewModel.toggleGenreFilter("Animation")
        val state = viewModel.uiState.value
        assertEquals(1, state.filteredMovies.size)
        assertEquals("Moana", state.filteredMovies.first().title)
    }

    @Test
    fun `clearing filters resets to all movies`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onSearchQueryChange("Moana")
        viewModel.toggleStatusFilter(MovieStatus.NOW_SHOWING)
        viewModel.clearFilters()
        val state = viewModel.uiState.value
        assertEquals(4, state.filteredMovies.size)
        assertTrue(state.searchQuery.isEmpty())
        assertTrue(state.selectedStatuses.isEmpty())
    }

    @Test
    fun `filter by date filters correctly`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.setDateFilter("2026-07-20")
        val state = viewModel.uiState.value
        assertTrue(state.filteredMovies.all { m -> m.schedules.any { it.date == "2026-07-20" } })
    }

    @Test
    fun `empty results for non-matching criteria`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onSearchQueryChange("NonExistentMovie")
        val state = viewModel.uiState.value
        assertTrue(state.filteredMovies.isEmpty())
    }
}
