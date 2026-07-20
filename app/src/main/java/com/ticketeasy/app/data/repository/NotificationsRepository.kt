package com.ticketeasy.app.data.repository

import com.ticketeasy.app.data.local.TicketEasyDatabaseHelper
import com.ticketeasy.app.data.model.AppNotification
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NotificationsRepository(
    private val dbHelper: TicketEasyDatabaseHelper,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun getNotifications(userId: Long): List<AppNotification> = withContext(dispatcher) {
        dbHelper.getNotificationsForUser(userId)
    }

    suspend fun getUnreadCount(userId: Long): Int = withContext(dispatcher) {
        dbHelper.getUnreadNotificationCount(userId)
    }

    suspend fun markAsRead(notificationId: Long): Boolean = withContext(dispatcher) {
        dbHelper.markNotificationAsRead(notificationId)
    }

    suspend fun markAllAsRead(userId: Long): Boolean = withContext(dispatcher) {
        dbHelper.markAllNotificationsAsRead(userId)
    }
}
