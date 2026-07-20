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
}
