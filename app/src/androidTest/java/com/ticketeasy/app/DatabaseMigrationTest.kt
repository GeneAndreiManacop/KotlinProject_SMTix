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
}
