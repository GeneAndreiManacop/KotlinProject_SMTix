package com.ticketeasy.app.data.repository

import com.ticketeasy.app.data.local.TicketEasyDatabaseHelper
import com.ticketeasy.app.data.model.Movie
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FavoritesRepository(
    private val dbHelper: TicketEasyDatabaseHelper,
    private val movieRepository: MovieRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun toggleFavorite(userId: Long, movie: Movie): Boolean = withContext(dispatcher) {
        val isFav = dbHelper.isFavorite(userId, movie.movieKey)
        if (isFav) {
            dbHelper.deleteFavorite(userId, movie.movieKey) > 0
            false
        } else {
            dbHelper.insertFavorite(userId, movie.movieKey, movie.title) != -1L
            true
        }
    }

    suspend fun getFavoriteKeys(userId: Long): Set<String> = withContext(dispatcher) {
        dbHelper.getFavoriteKeysForUser(userId).toSet()
    }

    suspend fun getFavoriteMovies(userId: Long): List<Movie> = withContext(dispatcher) {
        val records = dbHelper.getFavoritesForUser(userId)
        records.map { record ->
            movieRepository.getMovieByKey(record.movieKey) ?: Movie(
                movieKey = record.movieKey,
                title = record.movieTitle,
                year = "",
                rated = "",
                runtime = "",
                genres = emptyList(),
                plot = "Local data unavailable.",
                status = com.ticketeasy.app.data.model.MovieStatus.NOW_SHOWING,
                cinemaNumbers = emptyList(),
                posterResId = null,
                ticketPrice = 0.0
            )
        }
    }
}
