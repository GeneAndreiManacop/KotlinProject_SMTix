package com.ticketeasy.app.ui.viewmodel

import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.MovieStatus
import com.ticketeasy.app.data.repository.FavoritesRepository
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
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FavoritesRepository
    private lateinit var viewModel: FavoritesViewModel

    private val movie = Movie(
        movieKey = "moana",
        title = "Moana",
        year = "2016",
        rated = "PG",
        runtime = "107 min",
        genres = listOf("Animation"),
        plot = "Plot",
        status = MovieStatus.NOW_SHOWING,
        cinemaNumbers = listOf(1),
        posterResId = null,
        ticketPrice = 350.0
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock(FavoritesRepository::class.java)
        viewModel = FavoritesViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadFavorites updates state with keys and movies`() = runTest {
        `when`(repository.getFavoriteKeys(1L)).thenReturn(setOf("moana"))
        `when`(repository.getFavoriteMovies(1L)).thenReturn(listOf(movie))

        viewModel.loadFavorites(1L)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(setOf("moana"), state.favoriteKeys)
        assertEquals(1, state.favoriteMovies.size)
        assertEquals("Moana", state.favoriteMovies.first().title)
    }

    @Test
    fun `toggleFavorite refreshes state`() = runTest {
        `when`(repository.getFavoriteKeys(1L)).thenReturn(setOf("moana"))
        `when`(repository.getFavoriteMovies(1L)).thenReturn(listOf(movie))

        viewModel.toggleFavorite(1L, movie)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(setOf("moana"), state.favoriteKeys)
        assertEquals(1, state.favoriteMovies.size)
    }

    @Test
    fun `clearState resets to initial state`() = runTest {
        `when`(repository.getFavoriteKeys(1L)).thenReturn(setOf("moana"))
        `when`(repository.getFavoriteMovies(1L)).thenReturn(listOf(movie))

        viewModel.loadFavorites(1L)
        testDispatcher.scheduler.advanceUntilIdle()
        
        viewModel.clearState()
        
        val state = viewModel.uiState.value
        assertTrue(state.favoriteKeys.isEmpty())
        assertTrue(state.favoriteMovies.isEmpty())
    }
}
