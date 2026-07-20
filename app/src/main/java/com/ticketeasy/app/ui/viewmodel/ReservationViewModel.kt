package com.ticketeasy.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.PaymentMethod
import com.ticketeasy.app.data.model.ReservationDraft
import com.ticketeasy.app.data.model.Seat
import com.ticketeasy.app.data.model.SeatState
import com.ticketeasy.app.data.model.Showtime
import com.ticketeasy.app.data.model.TicketReservation
import com.ticketeasy.app.data.repository.ReservationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReservationUiState(
    val isLoading: Boolean = false,
    val movie: Movie? = null,
    val showtime: Showtime? = null,
    val seatLayout: List<Seat> = emptyList(),
    val selectedSeats: Set<String> = emptySet(),
    val unavailableSeats: Set<String> = emptySet(),
    val maxSeats: Int = 6,
    val error: String? = null,
    val draft: ReservationDraft? = null,
    val selectedPaymentMethod: PaymentMethod? = null,
    val isConfirming: Boolean = false,
    val confirmedTicketId: String? = null,
    val ticketReservation: TicketReservation? = null,
    val infoMessage: String? = null
) {
    val selectedCount: Int = selectedSeats.size
    val pricePerSeat: Double = showtime?.price ?: 0.0
    val totalAmount: Double = selectedCount * pricePerSeat
    val canContinue: Boolean = selectedCount > 0 && error == null
}

class ReservationViewModel(
    private val repository: ReservationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReservationUiState())
    val uiState: StateFlow<ReservationUiState> = _uiState.asStateFlow()

    fun loadReservationData(movieKey: String, showtimeId: String, userId: Long) {
        if (_uiState.value.movie?.movieKey == movieKey && _uiState.value.showtime?.id == showtimeId) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, infoMessage = null) }
            
            val movie = repository.getMovieByKey(movieKey)
            if (movie == null) {
                _uiState.update { it.copy(isLoading = false, error = "Movie not found.") }
                return@launch
            }

            val showtime = repository.getShowtimeById(movie, showtimeId)
            if (showtime == null) {
                _uiState.update { it.copy(isLoading = false, error = "Showtime not found for this movie.") }
                return@launch
            }

            val reservedSeats = repository.getReservedSeats(
                movieKey, showtime.cinemaNumber, showtime.date, showtime.time
            )

            val layout = generateSeatLayout()
            
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    movie = movie,
                    showtime = showtime,
                    seatLayout = layout,
                    unavailableSeats = reservedSeats.toSet(),
                    selectedSeats = emptySet(),
                    draft = null
                )
            }
        }
    }

    private fun generateSeatLayout(): List<Seat> {
        val rows = listOf('A', 'B', 'C', 'D', 'E')
        val seatsPerRow = 6
        val layout = mutableListOf<Seat>()
        for (row in rows) {
            for (num in 1..seatsPerRow) {
                layout.add(Seat(label = "$row$num", row = row, number = num))
            }
        }
        return layout
    }

    fun toggleSeatSelection(label: String) {
        _uiState.update { state ->
            if (state.unavailableSeats.contains(label)) return@update state
            
            val newSelected = if (state.selectedSeats.contains(label)) {
                state.selectedSeats - label
            } else {
                if (state.selectedSeats.size >= state.maxSeats) {
                    return@update state.copy(infoMessage = "You can select up to ${state.maxSeats} seats.")
                }
                state.selectedSeats + label
            }
            state.copy(selectedSeats = newSelected, infoMessage = null)
        }
    }

    fun clearInfoMessage() {
        _uiState.update { it.copy(infoMessage = null) }
    }

    suspend fun prepareSummary(userId: Long): Boolean {
        val state = _uiState.value
        val movie = state.movie ?: return false
        val showtime = state.showtime ?: return false
        
        // Re-check availability
        val latestReserved = repository.getReservedSeats(
            movie.movieKey, showtime.cinemaNumber, showtime.date, showtime.time
        ).toSet()
        
        val newlyUnavailable = state.selectedSeats.intersect(latestReserved)
        if (newlyUnavailable.isNotEmpty()) {
            _uiState.update { it.copy(
                unavailableSeats = latestReserved,
                selectedSeats = state.selectedSeats - newlyUnavailable,
                infoMessage = "Some selected seats just became unavailable."
            )}
            return false
        }

        val draft = ReservationDraft(
            userId = userId,
            movieKey = movie.movieKey,
            movieTitle = movie.title,
            showtimeId = showtime.id,
            cinemaNumber = showtime.cinemaNumber,
            showDate = showtime.date,
            showTime = showtime.time,
            selectedSeats = state.selectedSeats.toList().sorted(),
            pricePerSeat = showtime.price,
            totalAmount = state.totalAmount
        )
        
        _uiState.update { it.copy(draft = draft) }
        return true
    }

    fun clearDraft() {
        _uiState.update { it.copy(draft = null, selectedPaymentMethod = null, confirmedTicketId = null, ticketReservation = null) }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(selectedPaymentMethod = method) }
    }

    fun confirmSimulatedPayment() {
        val state = _uiState.value
        val draft = state.draft ?: return
        val method = state.selectedPaymentMethod ?: return

        if (state.isConfirming) return

        viewModelScope.launch {
            _uiState.update { it.copy(isConfirming = true, error = null) }
            
            val ticketId = repository.confirmReservation(draft, method.label)
            
            if (ticketId != null) {
                _uiState.update { it.copy(
                    isConfirming = false,
                    confirmedTicketId = ticketId,
                    selectedSeats = emptySet(),
                    infoMessage = null
                ) }
            } else {
                _uiState.update { it.copy(
                    isConfirming = false,
                    error = "Payment failed. One or more seats may have been taken. Please try again."
                ) }
            }
        }
    }

    fun loadTicketDetails(ticketId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val reservation = repository.getReservationByTicketId(ticketId)
            if (reservation != null) {
                _uiState.update { it.copy(isLoading = false, ticketReservation = reservation) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = "Ticket not found.") }
            }
        }
    }

    class Factory(private val repository: ReservationRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ReservationViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ReservationViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
