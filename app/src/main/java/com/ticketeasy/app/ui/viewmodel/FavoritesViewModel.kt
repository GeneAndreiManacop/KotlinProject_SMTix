package com.ticketeasy.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.repository.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val isLoading: Boolean = false,
    val favoriteKeys: Set<String> = emptySet(),
    val favoriteMovies: List<Movie> = emptyList(),
    val error: String? = null
)

class FavoritesViewModel(private val repository: FavoritesRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    fun loadFavorites(userId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val keys = repository.getFavoriteKeys(userId)
                val movies = repository.getFavoriteMovies(userId)
                _uiState.update { it.copy(isLoading = false, favoriteKeys = keys, favoriteMovies = movies) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun toggleFavorite(userId: Long, movie: Movie) {
        viewModelScope.launch {
            try {
                repository.toggleFavorite(userId, movie)
                // Refresh both keys and the full list to keep UI in sync
                val keys = repository.getFavoriteKeys(userId)
                val movies = repository.getFavoriteMovies(userId)
                _uiState.update { it.copy(favoriteKeys = keys, favoriteMovies = movies) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun clearState() {
        _uiState.value = FavoritesUiState()
    }

    class Factory(private val repository: FavoritesRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FavoritesViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return FavoritesViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
