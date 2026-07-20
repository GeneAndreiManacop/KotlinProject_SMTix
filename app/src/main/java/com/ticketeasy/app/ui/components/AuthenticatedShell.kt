package com.ticketeasy.app.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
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
    unreadCount: Int = 0,
    onBackClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onNavigate: (String) -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            com.ticketeasy.app.ui.components.TicketEasyTopBar(
                title = title,
                showBack = showBack,
                showNotifications = showNotifications,
                unreadCount = unreadCount,
                onBackClick = onBackClick,
                onNotificationsClick = onNotificationsClick,
                actions = actions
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
