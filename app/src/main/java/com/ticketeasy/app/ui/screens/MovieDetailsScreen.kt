package com.ticketeasy.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ticketeasy.app.R
import com.ticketeasy.app.data.model.Movie
import com.ticketeasy.app.data.model.Showtime
import com.ticketeasy.app.ui.components.AppImagePlaceholder
import com.ticketeasy.app.ui.components.EnrichmentWarning
import com.ticketeasy.app.ui.components.PlaceholderType
import com.ticketeasy.app.ui.viewmodel.FavoritesViewModel
import com.ticketeasy.app.ui.viewmodel.MovieDetailsViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun MovieDetailsScreen(
    movieKey: String,
    onBack: () -> Unit,
    onContinue: (String, String) -> Unit,
    viewModel: MovieDetailsViewModel,
    favoritesViewModel: FavoritesViewModel,
    userId: Long
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val favoritesState by favoritesViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(movieKey) {
        viewModel.loadMovie(movieKey)
    }

    Scaffold(
        topBar = {
            com.ticketeasy.app.ui.components.TicketEasyTopBar(
                title = stringResource(R.string.title_movie_details),
                showBack = true,
                onBackClick = onBack,
                actions = {
                    state.movie?.let { movie ->
                        val isFavorite = favoritesState.favoriteKeys.contains(movie.movieKey)
                        IconButton(onClick = { 
                            if (userId != -1L) favoritesViewModel.toggleFavorite(userId, movie) 
                        }) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (isFavorite) stringResource(R.string.acc_remove_favorite) else stringResource(R.string.acc_add_favorite)
                            )
                        }
                    }
                }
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
            } else if (state.error != null) {
                Text(
                    text = state.error!!,
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                state.movie?.let { movie ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        AppImagePlaceholder(
                            type = PlaceholderType.HERO,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentDescription = "${movie.title} banner"
                        )

                        state.enrichmentMessage?.let { msg ->
                            EnrichmentWarning(
                                message = msg,
                                onRetry = { viewModel.loadMovie(movieKey) }
                            )
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = movie.title,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = movie.rated,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${movie.runtime} • ${movie.year}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Text(
                                text = movie.genres.joinToString(", "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = stringResource(R.string.label_plot_summary),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = movie.plot,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = stringResource(R.string.label_cinema) + ": ${movie.cinemaNumbers.joinToString(", ")}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Ticket Price: ₱${"%.2f".format(movie.ticketPrice)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                            
                            Text(
                                text = stringResource(R.string.label_select_date),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            
                            if (state.availableDates.isEmpty()) {
                                Text(
                                    text = "No dates available for this movie.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(top = 8.dp),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            } else {
                                DateSelector(
                                    dates = state.availableDates,
                                    selectedDate = state.selectedDate,
                                    onDateSelected = { viewModel.selectDate(it) }
                                )

                                if (state.selectedDate != null) {
                                    Spacer(modifier = Modifier.height(24.dp))
                                    Text(
                                        text = stringResource(R.string.label_select_showtime),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    ShowtimeSelector(
                                        showtimes = state.filteredShowtimes,
                                        selectedShowtimeId = state.selectedShowtimeId,
                                        onShowtimeSelected = { viewModel.selectShowtime(it) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(32.dp))
                            
                            Button(
                                onClick = { 
                                    state.selectedShowtimeId?.let { onContinue(movie.movieKey, it) }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = state.isContinueEnabled
                            ) {
                                Text(stringResource(R.string.action_continue))
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DateSelector(
    dates: List<String>,
    selectedDate: String?,
    onDateSelected: (String) -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    LazyRow(
        modifier = Modifier.padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(end = 16.dp)
    ) {
        items(dates) { dateStr ->
            val sdf = SimpleDateFormat("yyyy-MM-dd", locale)
            val date = sdf.parse(dateStr)
            val cal = Calendar.getInstance()
            if (date != null) cal.time = date

            val dayNameSdf = SimpleDateFormat("EEE", locale)
            val dayName = if (date != null) dayNameSdf.format(date) else ""
            val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH).toString()
            val isSelected = dateStr == selectedDate
            
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onDateSelected(dateStr) }
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = dayOfMonth,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ShowtimeSelector(
    showtimes: List<Showtime>,
    selectedShowtimeId: String?,
    onShowtimeSelected: (String) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        showtimes.chunked(3).forEach { rowShowtimes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowShowtimes.forEach { showtime ->
                    val isSelected = showtime.id == selectedShowtimeId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onShowtimeSelected(showtime.id) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = showtime.time,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // Fill space if less than 3 items in a row
                repeat(3 - rowShowtimes.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
