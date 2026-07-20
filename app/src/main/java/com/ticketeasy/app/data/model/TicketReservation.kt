package com.ticketeasy.app.data.model

data class TicketReservation(
    val id: Long,
    val ticketId: String,
    val userId: Long,
    val movieKey: String,
    val movieTitle: String,
    val cinemaNumber: Int,
    val showDate: String,
    val showTime: String,
    val selectedSeats: List<String>,
    val pricePerSeat: Double,
    val totalAmount: Double,
    val paymentMethod: String,
    val status: String,
    val createdAt: String
)
