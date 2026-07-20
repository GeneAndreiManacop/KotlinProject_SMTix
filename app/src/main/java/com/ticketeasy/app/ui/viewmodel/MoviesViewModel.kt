package com.ticketeasy.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.MovieStatus
import com.ticketeasy.app.data.remote.OmdbResult
import com.ticketeasy.app.data.remote.OmdbService
import com.ticketeasy.app.data.repository.MovieRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class EnrichmentStatus { IDLE, LOADING, SUCCESS, FALLBACK }

data class MoviesUiState(
    val isLoading: Boolean = false,
    val enrichmentStatus: EnrichmentStatus = EnrichmentStatus.IDLE,
    val movies: List<Movie> = emptyList(),
    val filteredMovies: List<Movie> = emptyList(),
    val searchQuery: String = "",
    val selectedStatuses: Set<MovieStatus> = emptySet(),
    val selectedGenres: Set<String> = emptySet(),
    val selectedCinemas: Set<Int> = emptySet(),
    val error: String? = null,
    val apiMessage: String? = null
)

class MoviesViewModel(
    private val repository: MovieRepository,
    private val omdbService: OmdbService? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(MoviesUiState())
    val uiState: StateFlow<MoviesUiState> = _uiState.asStateFlow()

    init {
        loadMovies()
    }

    private fun loadMovies() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val movies = repository.getMovies()
            _uiState.update { state ->
                val newState = state.copy(
                    isLoading = false,
                    movies = movies
                )
                newState.copy(filteredMovies = computeFilteredMovies(newState))
            }
            enrichMovies()
        }
    }

    fun retryEnrichment() {
        enrichMovies()
    }

    private fun enrichMovies() {
        viewModelScope.launch {
            _uiState.update { it.copy(enrichmentStatus = EnrichmentStatus.LOADING, apiMessage = null) }
            
            val currentMovies = _uiState.value.movies
            if (currentMovies.isEmpty()) {
                _uiState.update { it.copy(enrichmentStatus = EnrichmentStatus.IDLE) }
                return@launch
            }

            // Optional: check for API key once before starting enrichment
            if (omdbService != null) {
                // Using a dummy title just to check key status if needed, 
                // but we can just start and let the service handle it.
            }

            var enrichmentFailed = false
            var message: String? = null

            val enrichedMovies = currentMovies.map { movie ->
                async { repository.enrichMovie(movie) }
            }.awaitAll()

            // Heuristic to see if enrichment worked or failed for the set
            // In a real app we might track individual successes
            val anyChanged = enrichedMovies.zip(currentMovies).any { it.first != it.second }
            
            if (!anyChanged) {
                enrichmentFailed = true
                message = "Online movie details are unavailable. Showing local information."
                
                // Specific check for missing key to show a better message
                val result = omdbService?.fetchMovieMetadata("Moana")
                if (result is OmdbResult.MissingApiKey) {
                    message = "OMDb API key is not configured. Showing local information."
                }
            }

            _uiState.update { state ->
                val newState = state.copy(
                    enrichmentStatus = if (enrichmentFailed) EnrichmentStatus.FALLBACK else EnrichmentStatus.SUCCESS,
                    apiMessage = message,
                    movies = enrichedMovies
                )
                newState.copy(filteredMovies = computeFilteredMovies(newState))
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        omdbService?.cancelAllRequests()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            val newState = state.copy(searchQuery = query)
            newState.copy(filteredMovies = computeFilteredMovies(newState))
        }
    }

    fun toggleStatusFilter(status: MovieStatus) {
        _uiState.update { state ->
            val newStatuses = if (state.selectedStatuses.contains(status)) {
                state.selectedStatuses - status
            } else {
                state.selectedStatuses + status
            }
            val newState = state.copy(selectedStatuses = newStatuses)
            newState.copy(filteredMovies = computeFilteredMovies(newState))
        }
    }

    fun toggleGenreFilter(genre: String) {
        _uiState.update { state ->
            val newGenres = if (state.selectedGenres.contains(genre)) {
                state.selectedGenres - genre
            } else {
                state.selectedGenres + genre
            }
            val newState = state.copy(selectedGenres = newGenres)
            newState.copy(filteredMovies = computeFilteredMovies(newState))
        }
    }

    fun toggleCinemaFilter(cinema: Int) {
        _uiState.update { state ->
            val newCinemas = if (state.selectedCinemas.contains(cinema)) {
                state.selectedCinemas - cinema
            } else {
                state.selectedCinemas + cinema
            }
            val newState = state.copy(selectedCinemas = newCinemas)
            newState.copy(filteredMovies = computeFilteredMovies(newState))
        }
    }

    fun clearFilters() {
        _uiState.update { state ->
            val newState = state.copy(
                searchQuery = "",
                selectedStatuses = emptySet(),
                selectedGenres = emptySet(),
                selectedCinemas = emptySet()
            )
            newState.copy(filteredMovies = computeFilteredMovies(newState))
        }
    }

    private fun computeFilteredMovies(state: MoviesUiState): List<Movie> {
        return state.movies.filter { movie ->
            val matchesSearch = state.searchQuery.isEmpty() || 
                    movie.title.contains(state.searchQuery, ignoreCase = true)
            
            val matchesStatus = state.selectedStatuses.isEmpty() || 
                    state.selectedStatuses.contains(movie.status)
            
            val matchesGenre = state.selectedGenres.isEmpty() || 
                    movie.genres.any { state.selectedGenres.contains(it) }
            
            val matchesCinema = state.selectedCinemas.isEmpty() || 
                    movie.cinemaNumbers.any { state.selectedCinemas.contains(it) }

            matchesSearch && matchesStatus && matchesGenre && matchesCinema
        }
    }

    class Factory(
        private val repository: MovieRepository,
        private val omdbService: OmdbService? = null
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MoviesViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MoviesViewModel(repository, omdbService) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
