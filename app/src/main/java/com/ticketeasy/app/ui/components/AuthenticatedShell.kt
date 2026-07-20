package com.ticketeasy.app.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AuthenticatedShell(
    title: String,
    currentRoute: String?,
    showBack: Boolean = false,
    showNotifications: Boolean = true,
    onBackClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            TicketEasyTopBar(
                title = title,
                showBack = showBack,
                showNotifications = showNotifications,
                onBackClick = onBackClick,
                onNotificationsClick = onNotificationsClick
            )
        },
        bottomBar = {
            TicketEasyBottomNavigation(
                currentRoute = currentRoute,
                onNavigate = { screen -> onNavigate(screen.route) }
            )
        }
    ) { paddingValues ->
        content(paddingValues)
    }
}
