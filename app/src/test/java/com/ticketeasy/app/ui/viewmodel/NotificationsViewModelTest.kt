package com.ticketeasy.app.ui.viewmodel

import com.ticketeasy.app.data.model.AppNotification
import com.ticketeasy.app.data.repository.NotificationsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: NotificationsRepository
    private lateinit var viewModel: NotificationsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock(NotificationsRepository::class.java)
        viewModel = NotificationsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadNotifications updates state with data from repository`() = runTest {
        val notifications = listOf(mock(AppNotification::class.java))
        `when`(repository.getNotifications(1L)).thenReturn(notifications)
        `when`(repository.getUnreadCount(1L)).thenReturn(1)

        viewModel.loadNotifications(1L)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(notifications, state.notifications)
        assertEquals(1, state.unreadCount)
        assertEquals(false, state.isLoading)
    }

    @Test
    fun `markAsRead refreshes data`() = runTest {
        `when`(repository.getNotifications(1L)).thenReturn(emptyList())
        `when`(repository.getUnreadCount(1L)).thenReturn(0)

        viewModel.markAsRead(1L, 10L)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.uiState.value
        assertEquals(0, state.unreadCount)
    }

    @Test
    fun `markAllAsRead refreshes data`() = runTest {
        `when`(repository.getNotifications(1L)).thenReturn(emptyList())
        `when`(repository.getUnreadCount(1L)).thenReturn(0)

        viewModel.markAllAsRead(1L)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val state = viewModel.uiState.value
        assertEquals(0, state.unreadCount)
    }

    @Test
    fun `clearState resets to initial state`() = runTest {
        viewModel.clearState()
        val state = viewModel.uiState.value
        assertTrue(state.notifications.isEmpty())
        assertEquals(0, state.unreadCount)
    }
}
