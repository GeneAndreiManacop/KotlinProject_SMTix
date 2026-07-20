package com.ticketeasy.app

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ticketeasy.app.data.local.TicketEasyDatabaseHelper
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {
    @Test
    fun testDatabaseCreationAndReservedSeatsQuery() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val dbHelper = TicketEasyDatabaseHelper(appContext)
        
        // This will trigger onCreate or onUpgrade
        val db = dbHelper.writableDatabase
        assertTrue(db.isOpen)
        
        // Verify we can call getReservedSeats without crash (table exists)
        val reserved = dbHelper.getReservedSeats("moana", 1, "2026-07-20", "13:00")
        assertNotNull(reserved)
        assertTrue(reserved.isEmpty())
        
        db.close()
    }

    @Test
    fun testReservationInsertionAndNotificationTable() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val dbHelper = TicketEasyDatabaseHelper(appContext)
        
        val success = dbHelper.saveConfirmedReservation(
            ticketId = "TCKEY-MIGRATE-0001",
            userId = 1L,
            movieKey = "moana",
            movieTitle = "Moana",
            cinemaNumber = 1,
            showDate = "2026-07-20",
            showTime = "13:00",
            selectedSeats = "A1,A2",
            pricePerSeat = 350.0,
            totalAmount = 700.0,
            paymentMethod = "GCash"
        )
        
        assertTrue(success)
        
        val reservation = dbHelper.getReservationByTicketId("TCKEY-MIGRATE-0001")
        assertNotNull(reservation)
        assertEquals("Moana", reservation?.movieTitle)
        assertEquals(listOf("A1", "A2"), reservation?.selectedSeats)
    }

    @Test
    fun testUserIsolation() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val dbHelper = TicketEasyDatabaseHelper(appContext)

        // User 1 order
        dbHelper.saveConfirmedReservation(
            "TCKEY-U1", 1L, "m1", "M1", 1, "D1", "T1", "S1", 100.0, 100.0, "G"
        )
        // User 2 order
        dbHelper.saveConfirmedReservation(
            "TCKEY-U2", 2L, "m2", "M2", 2, "D2", "T2", "S2", 200.0, 200.0, "M"
        )

        val u1Orders = dbHelper.getReservationsForUser(1L)
        val u2Orders = dbHelper.getReservationsForUser(2L)

        assertEquals(1, u1Orders.size)
        assertEquals("TCKEY-U1", u1Orders[0].ticketId)
        assertEquals(1, u2Orders.size)
        assertEquals("TCKEY-U2", u2Orders[0].ticketId)
        
        val u1Notifs = dbHelper.getNotificationsForUser(1L)
        val u2Notifs = dbHelper.getNotificationsForUser(2L)
        
        assertEquals(1, u1Notifs.size)
        assertEquals(1, u2Notifs.size)
        assertNotEquals(u1Notifs[0].id, u2Notifs[0].id)
    }
}
