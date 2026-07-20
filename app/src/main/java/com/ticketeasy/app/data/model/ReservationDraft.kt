package com.ticketeasy.app.data.model

data class ReservationDraft(
    val userId: Long,
    val movieKey: String,
    val movieTitle: String,
    val showtimeId: String,
    val cinemaNumber: Int,
    val showDate: String,
    val showTime: String,
    val selectedSeats: List<String>,
    val pricePerSeat: Double,
    val totalAmount: Double
)
