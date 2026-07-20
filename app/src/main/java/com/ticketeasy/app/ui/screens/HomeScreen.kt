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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ticketeasy.app.ui.components.AppImagePlaceholder
import com.ticketeasy.app.ui.components.MovieCard
import com.ticketeasy.app.ui.components.PlaceholderType
import com.ticketeasy.app.ui.components.sampleMovies

@Composable
fun HomeScreen(
    paddingValues: PaddingValues,
    onViewMoreMovies: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Hello, Moviegoer!",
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
            label = "Special Promotion" // Optional label support
        )

        Spacer(modifier = Modifier.height(24.dp))

        SectionHeader(
            title = "Currently Screening",
            onActionClick = onViewMoreMovies
        )

        LazyRow(
            contentPadding = PaddingValues(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sampleMovies.take(3)) { movie ->
                MovieCard(
                    movie = movie,
                    modifier = Modifier.width(280.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionHeader(
            title = "Coming Soon",
            actionText = "View More",
            onActionClick = onViewMoreMovies
        )

        // Simple grid representation within scrollable column
        Column {
            sampleMovies.chunked(2).forEach { rowMovies ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    rowMovies.forEach { movie ->
                        MovieCard(
                            movie = movie,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowMovies.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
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
