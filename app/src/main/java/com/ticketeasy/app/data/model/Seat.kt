package com.ticketeasy.app.data.model

enum class SeatState {
    AVAILABLE,
    SELECTED,
    UNAVAILABLE
}

data class Seat(
    val label: String, // e.g., "A1"
    val row: Char,    // e.g., 'A'
    val number: Int,   // e.g., 1
    val state: SeatState = SeatState.AVAILABLE
)
