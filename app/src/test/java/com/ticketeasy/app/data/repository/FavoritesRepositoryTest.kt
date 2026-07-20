package com.ticketeasy.app.data.repository

import com.ticketeasy.app.data.local.TicketEasyDatabaseHelper
import com.ticketeasy.app.data.model.FavoriteRecord
import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.MovieStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesRepositoryTest {

    private lateinit var dbHelper: TicketEasyDatabaseHelper
    private lateinit var movieRepository: MovieRepository
    private lateinit var repository: FavoritesRepository
    private val testDispatcher = UnconfinedTestDispatcher()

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
        dbHelper = mock(TicketEasyDatabaseHelper::class.java)
        movieRepository = mock(MovieRepository::class.java)
        repository = FavoritesRepository(dbHelper, movieRepository, testDispatcher)
    }

    @Test
    fun `toggleFavorite adds when not favorited`() = runTest {
        `when`(dbHelper.isFavorite(1L, "moana")).thenReturn(false)
        `when`(dbHelper.insertFavorite(1L, "moana", "Moana")).thenReturn(1L)

        val result = repository.toggleFavorite(1L, movie)

        assertTrue(result)
        verify(dbHelper).insertFavorite(1L, "moana", "Moana")
    }

    @Test
    fun `toggleFavorite removes when already favorited`() = runTest {
        `when`(dbHelper.isFavorite(1L, "moana")).thenReturn(true)
        `when`(dbHelper.deleteFavorite(1L, "moana")).thenReturn(1)

        val result = repository.toggleFavorite(1L, movie)

        assertFalse(result)
        verify(dbHelper).deleteFavorite(1L, "moana")
    }

    @Test
    fun `getFavoriteMovies combines database and repository data`() = runTest {
        val records = listOf(
            FavoriteRecord(1, 1L, "moana", "Moana", "2026-07-20 12:00:00")
        )
        `when`(dbHelper.getFavoritesForUser(1L)).thenReturn(records)
        `when`(movieRepository.getMovieByKey("moana")).thenReturn(movie)

        val result = repository.getFavoriteMovies(1L)

        assertEquals(1, result.size)
        assertEquals("Moana", result[0].title)
        assertEquals("moana", result[0].movieKey)
    }

    @Test
    fun `getFavoriteMovies uses fallback when movie not in catalog`() = runTest {
        val records = listOf(
            FavoriteRecord(1, 1L, "missing", "Missing Movie", "2026-07-20 12:00:00")
        )
        `when`(dbHelper.getFavoritesForUser(1L)).thenReturn(records)
        `when`(movieRepository.getMovieByKey("missing")).thenReturn(null)

        val result = repository.getFavoriteMovies(1L)

        assertEquals(1, result.size)
        assertEquals("Missing Movie", result[0].title)
        assertEquals("Local data unavailable.", result[0].plot)
    }
}
