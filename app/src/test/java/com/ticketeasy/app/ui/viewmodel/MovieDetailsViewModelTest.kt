package com.ticketeasy.app.ui.viewmodel

import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.MovieStatus
import com.ticketeasy.app.data.model.Showtime
import com.ticketeasy.app.data.repository.MovieRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
class MovieDetailsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var movieRepository: MovieRepository
    private lateinit var viewModel: MovieDetailsViewModel

    private val testMovie = Movie(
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
        ticketPrice = 350.0,
        schedules = listOf(
            Showtime("s1", "moana", 1, "2026-07-20", "13:00", 350.0),
            Showtime("s2", "moana", 1, "2026-07-20", "16:00", 350.0),
            Showtime("s3", "moana", 2, "2026-07-21", "19:00", 350.0)
        )
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        movieRepository = mock(MovieRepository::class.java)
        viewModel = MovieDetailsViewModel(movieRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadMovie success updates state with movie and dates`() = runTest {
        `when`(movieRepository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(movieRepository.enrichMovie(testMovie)).thenReturn(testMovie)

        viewModel.loadMovie("moana")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.movie)
        assertEquals("moana", state.movie?.movieKey)
        assertEquals(listOf("2026-07-20", "2026-07-21"), state.availableDates)
        assertNull(state.error)
    }

    @Test
    fun `loadMovie with unknown key sets error`() = runTest {
        `when`(movieRepository.getMovieByKey("unknown")).thenReturn(null)

        viewModel.loadMovie("unknown")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.movie)
        assertEquals("Movie not found.", state.error)
    }

    @Test
    fun `selectDate filters showtimes and clears previous selection`() = runTest {
        `when`(movieRepository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(movieRepository.enrichMovie(testMovie)).thenReturn(testMovie)

        viewModel.loadMovie("moana")
        testDispatcher.scheduler.advanceUntilIdle()
        
        viewModel.selectDate("2026-07-20")
        viewModel.selectShowtime("s1")
        
        assertEquals("s1", viewModel.uiState.value.selectedShowtimeId)
        
        viewModel.selectDate("2026-07-21")
        val state = viewModel.uiState.value
        assertEquals("2026-07-21", state.selectedDate)
        assertNull(state.selectedShowtimeId)
        assertEquals(1, state.filteredShowtimes.size)
        assertEquals("s3", state.filteredShowtimes.first().id)
    }

    @Test
    fun `isContinueEnabled works correctly`() = runTest {
        `when`(movieRepository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(movieRepository.enrichMovie(testMovie)).thenReturn(testMovie)

        viewModel.loadMovie("moana")
        testDispatcher.scheduler.advanceUntilIdle()
        
        assertFalse(viewModel.uiState.value.isContinueEnabled)
        
        viewModel.selectDate("2026-07-20")
        assertFalse(viewModel.uiState.value.isContinueEnabled)
        
        viewModel.selectShowtime("s1")
        assertTrue(viewModel.uiState.value.isContinueEnabled)
    }

    @Test
    fun `enrichment failure shows fallback message`() = runTest {
        `when`(movieRepository.getMovieByKey("moana")).thenReturn(testMovie)
        `when`(movieRepository.enrichMovie(testMovie)).thenReturn(testMovie) // Same object = not enriched

        viewModel.loadMovie("moana")
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isEnriched)
        assertEquals("Online details unavailable. Showing local info.", state.enrichmentMessage)
    }
}
