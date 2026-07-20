package com.ticketeasy.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.Showtime
import com.ticketeasy.app.data.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Manages movie details and schedule selection. */
class MovieDetailsViewModel(
    private val movieRepository: MovieRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MovieDetailsUiState())
    val uiState: StateFlow<MovieDetailsUiState> = _uiState.asStateFlow()

    fun loadMovie(movieKey: String) {
        if (_uiState.value.movie?.movieKey == movieKey) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            val localMovie = movieRepository.getMovieByKey(movieKey)
            if (localMovie == null) {
                _uiState.update { it.copy(isLoading = false, error = "Movie not found.") }
                return@launch
            }

            _uiState.update { state ->
                val dates = localMovie.schedules.map { it.date }.distinct().sorted()
                state.copy(
                    movie = localMovie,
                    availableDates = dates,
                    isLoading = false
                )
            }

            val enrichedMovie = movieRepository.enrichMovie(localMovie) // Enriches via OMDb.
            val isEnriched = enrichedMovie != localMovie
            
            _uiState.update { state ->
                state.copy(
                    movie = enrichedMovie,
                    isEnriched = isEnriched,
                    enrichmentMessage = if (!isEnriched) "Online details unavailable. Showing local info." else null
                )
            }
        }
    }

    fun selectDate(date: String) {
        _uiState.update { state ->
            val showtimes = state.movie?.schedules?.filter { it.date == date } ?: emptyList()
            state.copy(
                selectedDate = date,
                selectedShowtimeId = null, // Clears previous showtime.
                filteredShowtimes = showtimes
            )
        }
    }

    fun selectShowtime(showtimeId: String) {
        _uiState.update { it.copy(selectedShowtimeId = showtimeId) }
    }

    class Factory(private val movieRepository: MovieRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MovieDetailsViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MovieDetailsViewModel(movieRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

data class MovieDetailsUiState(
    val isLoading: Boolean = false,
    val movie: Movie? = null,
    val selectedDate: String? = null,
    val selectedShowtimeId: String? = null,
    val availableDates: List<String> = emptyList(),
    val filteredShowtimes: List<Showtime> = emptyList(),
    val error: String? = null,
    val isEnriched: Boolean = false,
    val enrichmentMessage: String? = null
) {
    val isContinueEnabled: Boolean = selectedDate != null && selectedShowtimeId != null
}
