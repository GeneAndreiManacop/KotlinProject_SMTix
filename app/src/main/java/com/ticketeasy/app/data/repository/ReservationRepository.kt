package com.ticketeasy.app.data.repository

import com.ticketeasy.app.data.local.TicketEasyDatabaseHelper
import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.ReservationDraft
import com.ticketeasy.app.data.model.Showtime
import com.ticketeasy.app.data.model.TicketReservation
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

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

    suspend fun confirmReservation(draft: ReservationDraft, paymentMethod: String): String? = withContext(dispatcher) {
        // Re-check seat availability one last time
        val reserved = dbHelper.getReservedSeats(
            draft.movieKey, draft.cinemaNumber, draft.showDate, draft.showTime
        ).toSet()
        
        val conflicts = draft.selectedSeats.intersect(reserved)
        if (conflicts.isNotEmpty()) {
            return@withContext null
        }

        val ticketId = generateUniqueTicketId()
        val success = dbHelper.saveConfirmedReservation(
            ticketId = ticketId,
            userId = draft.userId,
            movieKey = draft.movieKey,
            movieTitle = draft.movieTitle,
            cinemaNumber = draft.cinemaNumber,
            showDate = draft.showDate,
            showTime = draft.showTime,
            selectedSeats = draft.selectedSeats.joinToString(","),
            pricePerSeat = draft.pricePerSeat,
            totalAmount = draft.totalAmount,
            paymentMethod = paymentMethod
        )

        if (success) ticketId else null
    }

    private fun generateUniqueTicketId(): String {
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        var ticketId: String
        do {
            val sequence = String.format("%04d", Random.nextInt(1, 10000))
            ticketId = "TCKEY-$datePart-$sequence"
        } while (dbHelper.isTicketIdExists(ticketId))
        return ticketId
    }

    suspend fun getReservationByTicketId(ticketId: String): TicketReservation? = withContext(dispatcher) {
        dbHelper.getReservationByTicketId(ticketId)
    }
}
