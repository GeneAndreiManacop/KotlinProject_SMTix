package com.ticketeasy.app.data.repository

import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.MovieStatus
import com.ticketeasy.app.data.remote.OmdbMetadata
import com.ticketeasy.app.data.remote.OmdbResult
import com.ticketeasy.app.data.remote.OmdbService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovieRepositoryTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeOmdbService(var result: OmdbResult) : OmdbService {
        override suspend fun fetchMovieMetadata(title: String, year: String?): OmdbResult = result
        override fun cancelAllRequests() {}
        override fun isApiKeyConfigured(): Boolean = true
    }

    private val localMovie = Movie(
        movieKey = "moana",
        title = "Moana",
        year = "2016",
        rated = "PG",
        runtime = "107 min",
        genres = listOf("Animation"),
        plot = "Local plot",
        status = MovieStatus.NOW_SHOWING,
        cinemaNumbers = listOf(1),
        posterResId = null,
        ticketPrice = 350.0
    )

    @Test
    fun `enrichMovie with Success updates descriptive fields`() = runTest {
        val enrichedMetadata = OmdbMetadata(
            title = "Moana",
            year = "2016",
            rated = "PG-13", // Changed
            runtime = "113 min", // Changed
            genres = listOf("Animation", "Family"), // Expanded
            plot = "Enriched plot", // Changed
            posterUrl = "https://example.com/poster.jpg",
            imdbId = "tt123"
        )
        val repository = MovieRepository(FakeOmdbService(OmdbResult.Success(enrichedMetadata)), testDispatcher)

        val result = repository.enrichMovie(localMovie)

        assertEquals("PG-13", result.rated)
        assertEquals("113 min", result.runtime)
        assertEquals(listOf("Animation", "Family"), result.genres)
        assertEquals("Enriched plot", result.plot)
        assertEquals("https://example.com/poster.jpg", result.posterUrl)
        assertEquals("tt123", result.imdbId)
        // Verify local data is preserved
        assertEquals("moana", result.movieKey)
        assertEquals(MovieStatus.NOW_SHOWING, result.status)
        assertEquals(350.0, result.ticketPrice, 0.0)
    }

    @Test
    fun `enrichMovie with NotFound returns original movie`() = runTest {
        val repository = MovieRepository(FakeOmdbService(OmdbResult.NotFound("Not Found")), testDispatcher)

        val result = repository.enrichMovie(localMovie)

        assertEquals(localMovie, result)
    }

    @Test
    fun `enrichMovie with Failure returns original movie`() = runTest {
        val repository = MovieRepository(FakeOmdbService(OmdbResult.Failure("Error")), testDispatcher)

        val result = repository.enrichMovie(localMovie)

        assertEquals(localMovie, result)
    }

    @Test
    fun `enrichMovie with MissingApiKey returns original movie`() = runTest {
        val repository = MovieRepository(FakeOmdbService(OmdbResult.MissingApiKey), testDispatcher)

        val result = repository.enrichMovie(localMovie)

        assertEquals(localMovie, result)
    }
}
