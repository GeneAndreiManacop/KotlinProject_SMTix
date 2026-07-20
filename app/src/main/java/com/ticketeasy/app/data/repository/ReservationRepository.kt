package com.ticketeasy.app.data.repository

import com.ticketeasy.app.data.local.TicketEasyDatabaseHelper
import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.Showtime
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReservationRepository(
    private val dbHelper: TicketEasyDatabaseHelper,
    private val movieRepository: MovieRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun getMovieByKey(key: String): Movie? = withContext(dispatcher) {
        movieRepository.getMovieByKey(key)
    }

    suspend fun getReservedSeats(
        movieKey: String,
        cinemaNumber: Int,
        showDate: String,
        showTime: String
    ): List<String> = withContext(dispatcher) {
        dbHelper.getReservedSeats(movieKey, cinemaNumber, showDate, showTime)
    }
    
    fun getShowtimeById(movie: Movie, showtimeId: String): Showtime? {
        return movie.schedules.find { it.id == showtimeId }
    }
}
