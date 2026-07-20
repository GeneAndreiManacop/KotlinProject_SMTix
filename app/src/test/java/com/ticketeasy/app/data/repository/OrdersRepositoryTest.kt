package com.ticketeasy.app.data.repository

import com.ticketeasy.app.data.local.TicketEasyDatabaseHelper
import com.ticketeasy.app.data.model.TicketReservation
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`

@OptIn(ExperimentalCoroutinesApi::class)
class OrdersRepositoryTest {

    private lateinit var dbHelper: TicketEasyDatabaseHelper
    private lateinit var repository: OrdersRepository
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        dbHelper = mock(TicketEasyDatabaseHelper::class.java)
        repository = OrdersRepository(dbHelper, testDispatcher)
    }

    @Test
    fun `getOrders returns list from database`() = runTest {
        val orders = listOf(
            mock(TicketReservation::class.java),
            mock(TicketReservation::class.java)
        )
        `when`(dbHelper.getReservationsForUser(1L)).thenReturn(orders)

        val result = repository.getOrders(1L)

        assertEquals(2, result.size)
        assertEquals(orders, result)
    }

    @Test
    fun `getOrderByTicketId returns reservation from database`() = runTest {
        val order = mock(TicketReservation::class.java)
        `when`(dbHelper.getReservationByTicketId("TCKEY-1")).thenReturn(order)

        val result = repository.getOrderByTicketId("TCKEY-1")

        assertEquals(order, result)
    }
}
