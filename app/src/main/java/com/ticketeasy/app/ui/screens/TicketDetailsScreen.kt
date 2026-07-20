package com.ticketeasy.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ticketeasy.app.R
import com.ticketeasy.app.ui.components.AppImagePlaceholder
import com.ticketeasy.app.ui.components.PlaceholderType
import com.ticketeasy.app.ui.viewmodel.ReservationViewModel

/** Displays details of a confirmed ticket. */
@Composable
fun TicketDetailsScreen(
    ticketId: String,
    onBack: () -> Unit,
    viewModel: ReservationViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val reservation = state.ticketReservation

    LaunchedEffect(ticketId) {
        viewModel.loadTicketDetails(ticketId)
    }

    Scaffold(
        topBar = {
            com.ticketeasy.app.ui.components.TicketEasyTopBar(
                title = stringResource(R.string.title_ticket_details),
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
            } else if (state.error != null) {
                Text(
                    text = state.error!!,
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.error
                )
            } else if (reservation != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    AppImagePlaceholder(
                        type = PlaceholderType.QR_CODE,
                        modifier = Modifier.size(200.dp),
                        contentDescription = "Ticket QR Code Placeholder"
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = stringResource(R.string.label_ticket_id) + ": ${reservation.ticketId}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            TicketDetailRow("Movie", reservation.movieTitle)
                            TicketDetailRow(stringResource(R.string.label_cinema), "Cinema ${reservation.cinemaNumber}")
                            TicketDetailRow(stringResource(R.string.label_date), reservation.showDate)
                            TicketDetailRow(stringResource(R.string.label_time), reservation.showTime)
                            TicketDetailRow(stringResource(R.string.label_seats), reservation.selectedSeats.joinToString(", "))
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                            TicketDetailRow(stringResource(R.string.label_payment_method), reservation.paymentMethod)
                            TicketDetailRow(stringResource(R.string.label_total_amount), "₱${"%.2f".format(reservation.totalAmount)}", isBold = true)
                            TicketDetailRow(stringResource(R.string.label_status), reservation.status, valueColor = MaterialTheme.colorScheme.primary)
                            TicketDetailRow("Purchased on", reservation.createdAt)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    Button(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Done")
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun TicketDetailRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    valueColor: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f).padding(start = 16.dp)
        )
    }
}
