package com.ticketeasy.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ticketeasy.app.R
import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.MovieStatus
import com.ticketeasy.app.ui.components.EnrichmentLoading
import com.ticketeasy.app.ui.components.EnrichmentWarning
import com.ticketeasy.app.ui.components.MovieCard
import com.ticketeasy.app.ui.viewmodel.AuthViewModel
import com.ticketeasy.app.ui.viewmodel.EnrichmentStatus
import com.ticketeasy.app.ui.viewmodel.FavoritesViewModel
import com.ticketeasy.app.ui.viewmodel.MoviesViewModel
import com.ticketeasy.app.ui.viewmodel.MoviesUiState

/** Displays movie grid and provides filtering options. */
@Composable
fun MoviesScreen(
    paddingValues: PaddingValues,
    moviesViewModel: MoviesViewModel,
    favoritesViewModel: FavoritesViewModel,
    authViewModel: AuthViewModel,
    onMovieClick: (String) -> Unit
) {
    val state by moviesViewModel.uiState.collectAsStateWithLifecycle()
    val favoritesState by favoritesViewModel.uiState.collectAsStateWithLifecycle()
    val authState by authViewModel.profileState.collectAsStateWithLifecycle()
    
    val userId = authState.user?.id ?: -1L
    val allStatuses = MovieStatus.values()
    val allGenres = state.movies.flatMap { it.genres }.distinct().sorted()
    val allCinemas = (1..7).toList()

    var showFilters by remember { mutableStateOf(false) }

    if (showFilters) {
        FilterDialog(
            state = state,
            allCinemas = allCinemas,
            allGenres = allGenres,
            onDismiss = { showFilters = false },
            viewModel = moviesViewModel
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        if (state.enrichmentStatus == EnrichmentStatus.LOADING) {
            EnrichmentLoading()
        }
        
        state.apiMessage?.let { message ->
            EnrichmentWarning(
                message = message,
                onRetry = { moviesViewModel.retryEnrichment() }
            )
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { moviesViewModel.onSearchQueryChange(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search movies...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true
                )
                IconButton(onClick = { showFilters = true }) {
                    val hasAdvancedFilters = state.selectedCinemas.isNotEmpty() || state.selectedDate != null || state.selectedStartTime != null
                    BadgedBox(badge = { if (hasAdvancedFilters) Badge() }) {
                        Icon(Icons.Default.Settings, contentDescription = "Advanced Filters")
                    }
                }
            }

            // Status Filters
            LazyRow(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(allStatuses) { status ->
                    FilterChip(
                        selected = state.selectedStatuses.contains(status),
                        onClick = { moviesViewModel.toggleStatusFilter(status) },
                        label = { Text(status.label) }
                    )
                }
            }

            // Genre Filters
            LazyRow(
                modifier = Modifier.padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(allGenres) { genre ->
                    FilterChip(
                        selected = state.selectedGenres.contains(genre),
                        onClick = { moviesViewModel.toggleGenreFilter(genre) },
                        label = { Text(genre) }
                    )
                }
            }

            if (state.selectedStatuses.isNotEmpty() || state.selectedGenres.isNotEmpty() || 
                state.selectedCinemas.isNotEmpty() || state.searchQuery.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${state.filteredMovies.size} results found",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    TextButton(onClick = { moviesViewModel.clearFilters() }) {
                        Text(stringResource(R.string.action_clear_all))
                    }
                }
            }

            if (state.filteredMovies.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.msg_no_movies_found),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
                ) {
                    items(state.filteredMovies) { movie ->
                        MovieCard(
                            movie = movie,
                            isFavorite = favoritesState.favoriteKeys.contains(movie.movieKey),
                            onFavoriteToggle = {
                                if (userId != -1L) favoritesViewModel.toggleFavorite(userId, movie)
                            },
                            onClick = { onMovieClick(movie.movieKey) }
                        )
                    }
                }
            }
        }
    }
}

/** Provides advanced filtering in an AlertDialog. */
@Composable
fun FilterDialog(
    state: MoviesUiState,
    allCinemas: List<Int>,
    allGenres: List<String>,
    onDismiss: () -> Unit,
    viewModel: MoviesViewModel
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onDismiss) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.clearFilters() }) { Text(stringResource(R.string.action_clear_all)) }
        },
        title = { Text("Advanced Filters", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(text = "Cinema", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allCinemas) { cinema ->
                        FilterChip(
                            selected = state.selectedCinemas.contains(cinema),
                            onClick = { viewModel.toggleCinemaFilter(cinema) },
                            label = { Text("Cinema $cinema") }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(text = "Genres", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allGenres) { genre ->
                        FilterChip(
                            selected = state.selectedGenres.contains(genre),
                            onClick = { viewModel.toggleGenreFilter(genre) },
                            label = { Text(genre) }
                        )
                    }
                }
            }
        }
    )
}
