package com.ticketeasy.app.ui.viewmodel

import com.ticketeasy.app.data.model.TicketReservation
import com.ticketeasy.app.data.repository.OrdersRepository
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
class OrdersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: OrdersRepository
    private lateinit var viewModel: OrdersViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock(OrdersRepository::class.java)
        viewModel = OrdersViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadOrders updates state with list from repository`() = runTest {
        val orders = listOf(mock(TicketReservation::class.java))
        `when`(repository.getOrders(1L)).thenReturn(orders)

        viewModel.loadOrders(1L)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(orders, state.orders)
        assertEquals(false, state.isLoading)
    }

    @Test
    fun `clearState resets to initial state`() = runTest {
        val orders = listOf(mock(TicketReservation::class.java))
        `when`(repository.getOrders(1L)).thenReturn(orders)

        viewModel.loadOrders(1L)
        testDispatcher.scheduler.advanceUntilIdle()
        
        viewModel.clearState()
        
        val state = viewModel.uiState.value
        assertTrue(state.orders.isEmpty())
    }
}
