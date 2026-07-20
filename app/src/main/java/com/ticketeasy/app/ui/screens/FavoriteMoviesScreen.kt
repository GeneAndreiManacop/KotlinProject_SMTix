package com.ticketeasy.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ticketeasy.app.R
import com.ticketeasy.app.ui.components.MovieCard
import com.ticketeasy.app.ui.viewmodel.AuthViewModel
import com.ticketeasy.app.ui.viewmodel.FavoritesViewModel

/** Displays movies saved by the active user. */
@Composable
fun FavoriteMoviesScreen(
    onBack: () -> Unit,
    onBrowseMovies: () -> Unit,
    onMovieClick: (String) -> Unit,
    favoritesViewModel: FavoritesViewModel,
    authViewModel: AuthViewModel
) {
    val state by favoritesViewModel.uiState.collectAsStateWithLifecycle()
    val authState by authViewModel.profileState.collectAsStateWithLifecycle()
    val userId = authState.user?.id ?: -1L

    LaunchedEffect(userId) {
        if (userId != -1L) {
            favoritesViewModel.loadFavorites(userId)
        }
    }

    Scaffold(
        topBar = {
            com.ticketeasy.app.ui.components.TicketEasyTopBar(
                title = stringResource(R.string.title_favorites),
                showBack = true,
                onBackClick = onBack
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.favoriteMovies.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(R.string.msg_empty_favorites),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.padding(16.dp))
                    Button(onClick = onBrowseMovies) {
                        Text(stringResource(R.string.action_browse_movies))
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(state.favoriteMovies) { movie ->
                        MovieCard(
                            movie = movie,
                            isFavorite = true,
                            onFavoriteToggle = {
                                if (userId != -1L) favoritesViewModel.toggleFavorite(userId, movie)
                            },
                            onClick = { onMovieClick(movie.movieKey) }
                        )
                    }
                }
            }

            state.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                )
            }
        }
    }
}
