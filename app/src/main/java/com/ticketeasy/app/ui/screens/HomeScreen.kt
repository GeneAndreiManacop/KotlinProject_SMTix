package com.ticketeasy.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ticketeasy.app.data.model.MovieStatus
import com.ticketeasy.app.ui.components.AppImagePlaceholder
import com.ticketeasy.app.ui.components.EnrichmentLoading
import com.ticketeasy.app.ui.components.EnrichmentWarning
import com.ticketeasy.app.ui.components.MovieCard
import com.ticketeasy.app.ui.components.PlaceholderType
import com.ticketeasy.app.ui.viewmodel.AuthViewModel
import com.ticketeasy.app.ui.viewmodel.EnrichmentStatus
import com.ticketeasy.app.ui.viewmodel.FavoritesViewModel
import com.ticketeasy.app.ui.viewmodel.MoviesViewModel

@Composable
fun HomeScreen(
    paddingValues: PaddingValues,
    authViewModel: AuthViewModel,
    moviesViewModel: MoviesViewModel,
    favoritesViewModel: FavoritesViewModel,
    onViewMoreMovies: () -> Unit,
    onMovieClick: (String) -> Unit
) {
    val authState by authViewModel.profileState.collectAsStateWithLifecycle()
    val moviesState by moviesViewModel.uiState.collectAsStateWithLifecycle()
    val favoritesState by favoritesViewModel.uiState.collectAsStateWithLifecycle()

    val firstName = authState.user?.fullName?.trim()?.split(" ")?.firstOrNull() ?: "Moviegoer"
    val userId = authState.user?.id ?: -1L

    LaunchedEffect(userId) {
        if (userId != -1L) {
            favoritesViewModel.loadFavorites(userId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
    ) {
        if (moviesState.enrichmentStatus == EnrichmentStatus.LOADING) {
            EnrichmentLoading()
        }
        
        moviesState.apiMessage?.let { message ->
            EnrichmentWarning(
                message = message,
                onRetry = { moviesViewModel.retryEnrichment() }
            )
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Hello, $firstName!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

        Spacer(modifier = Modifier.height(16.dp))

        AppImagePlaceholder(
            type = PlaceholderType.HERO,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            showLabel = true,
            label = "Special Promotion"
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionHeader(
            title = "Currently Screening",
            onActionClick = onViewMoreMovies
        )

        val nowShowing = moviesState.movies.filter { it.status == MovieStatus.NOW_SHOWING }
        if (nowShowing.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(nowShowing) { movie ->
                    MovieCard(
                        movie = movie,
                        isFavorite = favoritesState.favoriteKeys.contains(movie.movieKey),
                        onFavoriteToggle = { 
                            if (userId != -1L) favoritesViewModel.toggleFavorite(userId, movie) 
                        },
                        onClick = { onMovieClick(movie.movieKey) },
                        modifier = Modifier.width(280.dp)
                    )
                }
            }
        } else {
            Text(
                text = "No movies currently showing.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionHeader(
            title = "Coming Soon",
            actionText = "View More",
            onActionClick = onViewMoreMovies
        )

        val comingSoon = moviesState.movies.filter { it.status == MovieStatus.COMING_SOON }
        Column {
            comingSoon.chunked(2).forEach { rowMovies ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    rowMovies.forEach { movie ->
                        MovieCard(
                            movie = movie,
                            isFavorite = favoritesState.favoriteKeys.contains(movie.movieKey),
                            onFavoriteToggle = { 
                                if (userId != -1L) favoritesViewModel.toggleFavorite(userId, movie) 
                            },
                            onClick = { onMovieClick(movie.movieKey) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowMovies.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            if (comingSoon.isEmpty()) {
                Text(
                    text = "Stay tuned for upcoming movies!",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        }
    }
}
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String = "View More",
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        TextButton(onClick = onActionClick) {
            Text(text = actionText)
        }
    }
}
