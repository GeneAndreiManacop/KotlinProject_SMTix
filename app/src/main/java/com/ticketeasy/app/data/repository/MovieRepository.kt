package com.ticketeasy.app.data.repository

import com.ticketeasy.app.data.local.LocalMovieDataSource
import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.remote.OmdbResult
import com.ticketeasy.app.data.remote.OmdbService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MovieRepository(
    private val omdbService: OmdbService? = null,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun getMovies(): List<Movie> = withContext(dispatcher) {
        LocalMovieDataSource.movies
    }

    suspend fun getMovieByKey(key: String): Movie? = withContext(dispatcher) {
        LocalMovieDataSource.movies.find { it.movieKey == key }
    }

    suspend fun enrichMovie(movie: Movie): Movie = withContext(dispatcher) {
        val service = omdbService ?: return@withContext movie
        
        when (val result = service.fetchMovieMetadata(movie.title, movie.year)) {
            is OmdbResult.Success -> {
                val metadata = result.metadata
                movie.copy(
                    year = if (metadata.year != "N/A") metadata.year else movie.year,
                    rated = metadata.rated,
                    runtime = metadata.runtime,
                    genres = if (metadata.genres.isNotEmpty()) metadata.genres else movie.genres,
                    plot = if (metadata.plot != "Movie description unavailable") metadata.plot else movie.plot,
                    // Poster URL is parsed but not used for display yet as per requirements
                    // imdbId is available if needed
                )
            }
            else -> movie // Return local data as fallback for any failure
        }
    }
}
