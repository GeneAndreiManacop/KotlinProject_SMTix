package com.ticketeasy.app.data.repository

import com.ticketeasy.app.data.local.TicketEasyDatabaseHelper
import com.ticketeasy.app.data.model.TicketReservation
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class OrdersRepository(
    private val dbHelper: TicketEasyDatabaseHelper,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun getOrders(userId: Long): List<TicketReservation> = withContext(dispatcher) {
        dbHelper.getReservationsForUser(userId)
    }

    suspend fun getOrderByTicketId(ticketId: String): TicketReservation? = withContext(dispatcher) {
        dbHelper.getReservationByTicketId(ticketId)
    }
}
