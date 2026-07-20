package com.ticketeasy.app.data.repository

import com.ticketeasy.app.data.local.TicketEasyDatabaseHelper
import com.ticketeasy.app.data.model.AppNotification
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsRepositoryTest {

    private lateinit var dbHelper: TicketEasyDatabaseHelper
    private lateinit var repository: NotificationsRepository
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        dbHelper = mock(TicketEasyDatabaseHelper::class.java)
        repository = NotificationsRepository(dbHelper, testDispatcher)
    }

    @Test
    fun `getNotifications returns list from database`() = runTest {
        val notifications = listOf(
            mock(AppNotification::class.java)
        )
        `when`(dbHelper.getNotificationsForUser(1L)).thenReturn(notifications)

        val result = repository.getNotifications(1L)

        assertEquals(1, result.size)
        assertEquals(notifications, result)
    }

    @Test
    fun `getUnreadCount returns count from database`() = runTest {
        `when`(dbHelper.getUnreadNotificationCount(1L)).thenReturn(5)
        val result = repository.getUnreadCount(1L)
        assertEquals(5, result)
    }

    @Test
    fun `markAsRead updates database`() = runTest {
        `when`(dbHelper.markNotificationAsRead(10L)).thenReturn(true)
        val result = repository.markAsRead(10L)
        assertTrue(result)
    }

    @Test
    fun `markAllAsRead updates database`() = runTest {
        `when`(dbHelper.markAllNotificationsAsRead(1L)).thenReturn(true)
        val result = repository.markAllAsRead(1L)
        assertTrue(result)
    }
}
