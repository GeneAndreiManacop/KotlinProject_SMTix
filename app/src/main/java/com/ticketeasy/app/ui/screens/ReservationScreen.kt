package com.ticketeasy.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ticketeasy.app.data.model.Seat
import com.ticketeasy.app.ui.viewmodel.ReservationViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservationScreen(
    movieKey: String,
    showtimeId: String,
    userId: Long,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    viewModel: ReservationViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LaunchedEffect(movieKey, showtimeId, userId) {
        viewModel.loadReservationData(movieKey, showtimeId, userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Seats") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                val movie = state.movie
                val showtime = state.showtime
                if (movie != null && showtime != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = movie.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Cinema ${showtime.cinemaNumber} • ${showtime.date} • ${showtime.time}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Screen Indicator
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(8.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(4.dp)
                        ) {}
                        Text(
                            text = "SCREEN",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                        )

                        // Seat Grid
                        SeatGrid(
                            seatLayout = state.seatLayout,
                            selectedSeats = state.selectedSeats,
                            unavailableSeats = state.unavailableSeats,
                            onSeatClick = { viewModel.toggleSeatSelection(it) }
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Legend
                        SeatLegend()

                        Spacer(modifier = Modifier.height(32.dp))

                        // Selection Info
                        SelectionSummary(
                            selectedCount = state.selectedCount,
                            selectedLabels = state.selectedSeats.toList().sorted(),
                            pricePerSeat = state.pricePerSeat,
                            totalAmount = state.totalAmount
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                scope.launch {
                                    if (viewModel.prepareSummary(userId)) {
                                        onContinue()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = state.canContinue
                        ) {
                            Text("Continue")
                        }
                    }
                }
            }

            state.infoMessage?.let { message ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    action = {
                        TextButton(onClick = { viewModel.clearInfoMessage() }) {
                            Text("Dismiss")
                        }
                    }
                ) {
                    Text(message)
                }
            }
        }
    }
}

@Composable
fun SeatGrid(
    seatLayout: List<Seat>,
    selectedSeats: Set<String>,
    unavailableSeats: Set<String>,
    onSeatClick: (String) -> Unit
) {
    val rows = seatLayout.groupBy { it.row }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { (_, rowSeats) ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowSeats.forEach { seat ->
                    val isSelected = selectedSeats.contains(seat.label)
                    val isUnavailable = unavailableSeats.contains(seat.label)
                    
                    val backgroundColor = when {
                        isUnavailable -> MaterialTheme.colorScheme.surfaceVariant
                        isSelected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                    
                    val contentColor = when {
                        isUnavailable -> MaterialTheme.colorScheme.outline
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                    }

                    Box(
                        modifier = Modifier
                            .size(width = 40.dp, height = 40.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(backgroundColor)
                            .clickable(enabled = !isUnavailable) { onSeatClick(seat.label) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = seat.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SeatLegend() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        LegendItem("Available", MaterialTheme.colorScheme.primaryContainer)
        LegendItem("Selected", MaterialTheme.colorScheme.primary)
        LegendItem("Unavailable", MaterialTheme.colorScheme.surfaceVariant)
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun SelectionSummary(
    selectedCount: Int,
    selectedLabels: List<String>,
    pricePerSeat: Double,
    totalAmount: Double
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Selected Seats ($selectedCount):", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = if (selectedLabels.isEmpty()) "None" else selectedLabels.joinToString(", "),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Price per seat:", style = MaterialTheme.typography.bodyMedium)
            Text(text = "₱${"%.2f".format(pricePerSeat)}", style = MaterialTheme.typography.bodyMedium)
        }
        Divider(modifier = Modifier.padding(vertical = 12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Total Amount:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "₱${"%.2f".format(totalAmount)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
