package com.ticketeasy.app.data.model

import androidx.annotation.DrawableRes

enum class MovieStatus(val label: String) {
    NOW_SHOWING("Now Showing"),
    COMING_SOON("Coming Soon"),
    ADVANCE_BOOKING("Advance Booking"),
    SPECIAL_SCREENING("Special Screening")
}

data class Showtime(
    val id: String,
    val movieKey: String,
    val cinemaNumber: Int,
    val date: String, // YYYY-MM-DD
    val time: String,
    val price: Double
)

data class Movie(
    val movieKey: String,
    val title: String,
    val year: String,
    val rated: String,
    val runtime: String,
    val genres: List<String>,
    val plot: String,
    val status: MovieStatus,
    val cinemaNumbers: List<Int>,
    @DrawableRes val posterResId: Int?,
    @DrawableRes val backdropResId: Int? = null,
    val schedules: List<Showtime> = emptyList(),
    val ticketPrice: Double = 0.0,
    val imdbId: String? = null,
    val posterUrl: String? = null
)
