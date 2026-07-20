package com.ticketeasy.app.data.local

import com.ticketeasy.app.R
import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.MovieStatus
import com.ticketeasy.app.data.model.Showtime

object LocalMovieDataSource {
    val movies = listOf(
        Movie(
            movieKey = "moana",
            title = "Moana",
            year = "2016",
            rated = "PG",
            runtime = "107 min",
            genres = listOf("Animation", "Adventure", "Comedy"),
            plot = "In Ancient Polynesia, when a terrible curse incurred by the Demigod Maui reaches Moana's island, she answers the Ocean's call to seek out the Demigod to set things right.",
            status = MovieStatus.NOW_SHOWING,
            cinemaNumbers = listOf(1, 2),
            posterResId = R.drawable.poster_moana,
            ticketPrice = 350.0,
            schedules = listOf(
                Showtime("moana-1-1300", "moana", 1, "2026-07-20", "13:00", 350.0),
                Showtime("moana-1-1600", "moana", 1, "2026-07-20", "16:00", 350.0),
                Showtime("moana-2-1900", "moana", 2, "2026-07-20", "19:00", 350.0)
            )
        ),
        Movie(
            movieKey = "toy_story_5",
            title = "Toy Story 5",
            year = "2026",
            rated = "G",
            runtime = "90 min",
            genres = listOf("Animation", "Adventure", "Family"),
            plot = "The toys are back for another adventure as they navigate the challenges of the modern world.",
            status = MovieStatus.COMING_SOON,
            cinemaNumbers = listOf(3),
            posterResId = R.drawable.poster_toy_story_5,
            ticketPrice = 300.0,
            schedules = listOf(
                Showtime("toy5-3-1100", "toy_story_5", 3, "2026-07-21", "11:00", 300.0)
            )
        ),
        Movie(
            movieKey = "the_odyssey",
            title = "The Odyssey",
            year = "2025",
            rated = "PG-13",
            runtime = "140 min",
            genres = listOf("Adventure", "Drama", "Fantasy"),
            plot = "A grand retelling of the Greek epic, following Odysseus on his long journey home after the Trojan War.",
            status = MovieStatus.ADVANCE_BOOKING,
            cinemaNumbers = listOf(4, 5),
            posterResId = R.drawable.poster_the_odyssey,
            ticketPrice = 400.0,
            schedules = listOf(
                Showtime("ody-4-1400", "the_odyssey", 4, "2026-07-22", "14:00", 400.0),
                Showtime("ody-5-1730", "the_odyssey", 5, "2026-07-22", "17:30", 400.0)
            )
        ),
        Movie(
            movieKey = "backrooms",
            title = "Backrooms",
            year = "2025",
            rated = "R",
            runtime = "95 min",
            genres = listOf("Horror", "Mystery", "Thriller"),
            plot = "A group of friends accidentally noclip out of reality and find themselves trapped in an endless maze of empty rooms.",
            status = MovieStatus.SPECIAL_SCREENING,
            cinemaNumbers = listOf(6, 7),
            posterResId = R.drawable.poster_backrooms,
            ticketPrice = 450.0,
            schedules = listOf(
                Showtime("back-6-2100", "backrooms", 6, "2026-07-23", "21:00", 450.0),
                Showtime("back-7-2330", "backrooms", 7, "2026-07-23", "23:30", 450.0)
            )
        )
    )
}
