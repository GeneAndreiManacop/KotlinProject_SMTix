package com.ticketeasy.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.ticketeasy.app.data.model.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Stores local application data in SQLite. */
class TicketEasyDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ticketeasy.db"
        private const val DATABASE_VERSION = 4

        private const val TABLE_USERS = "users"
        private const val COLUMN_ID = "id"
        private const val COLUMN_FULL_NAME = "full_name"
        private const val COLUMN_AGE = "age"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_MOBILE = "mobile_number"
        private const val COLUMN_PASSWORD_HASH = "password_hash"
        private const val COLUMN_PASSWORD_SALT = "password_salt"
        private const val COLUMN_CREATED_AT = "created_at"

        private const val TABLE_FAVORITES = "favorites"
        private const val COLUMN_FAV_ID = "id"
        private const val COLUMN_FAV_USER_ID = "user_id"
        private const val COLUMN_FAV_MOVIE_KEY = "movie_key"
        private const val COLUMN_FAV_MOVIE_TITLE = "movie_title"
        private const val COLUMN_FAV_SAVED_AT = "saved_at"

        private const val TABLE_RESERVATIONS = "reservations"
        private const val COLUMN_RES_ID = "id"
        private const val COLUMN_RES_TICKET_ID = "ticket_id"
        private const val COLUMN_RES_USER_ID = "user_id"
        private const val COLUMN_RES_MOVIE_KEY = "movie_key"
        private const val COLUMN_RES_MOVIE_TITLE = "movie_title"
        private const val COLUMN_RES_CINEMA_NUMBER = "cinema_number"
        private const val COLUMN_RES_SHOW_DATE = "show_date"
        private const val COLUMN_RES_SHOW_TIME = "show_time"
        private const val COLUMN_RES_SELECTED_SEATS = "selected_seats"
        private const val COLUMN_RES_PRICE_PER_SEAT = "price_per_seat"
        private const val COLUMN_RES_TOTAL_AMOUNT = "total_amount"
        private const val COLUMN_RES_PAYMENT_METHOD = "payment_method"
        private const val COLUMN_RES_STATUS = "status"
        private const val COLUMN_RES_CREATED_AT = "created_at"

        private const val TABLE_NOTIFICATIONS = "notifications"
        private const val COLUMN_NOTIF_ID = "id"
        private const val COLUMN_NOTIF_USER_ID = "user_id"
        private const val COLUMN_NOTIF_TITLE = "title"
        private const val COLUMN_NOTIF_MESSAGE = "message"
        private const val COLUMN_NOTIF_TICKET_ID = "ticket_id"
        private const val COLUMN_NOTIF_IS_READ = "is_read"
        private const val COLUMN_NOTIF_CREATED_AT = "created_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = """
            CREATE TABLE IF NOT EXISTS $TABLE_USERS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FULL_NAME TEXT NOT NULL,
                $COLUMN_AGE INTEGER NOT NULL,
                $COLUMN_EMAIL TEXT NOT NULL UNIQUE,
                $COLUMN_MOBILE TEXT NOT NULL,
                $COLUMN_PASSWORD_HASH TEXT NOT NULL,
                $COLUMN_PASSWORD_SALT TEXT NOT NULL,
                $COLUMN_CREATED_AT TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createUsersTable)

        createFavoritesTable(db)
        createReservationsTable(db)
        createNotificationsTable(db)
    }

    private fun createFavoritesTable(db: SQLiteDatabase) {
        val createFavoritesTable = """
            CREATE TABLE IF NOT EXISTS $TABLE_FAVORITES (
                $COLUMN_FAV_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_FAV_USER_ID INTEGER NOT NULL,
                $COLUMN_FAV_MOVIE_KEY TEXT NOT NULL,
                $COLUMN_FAV_MOVIE_TITLE TEXT NOT NULL,
                $COLUMN_FAV_SAVED_AT TEXT NOT NULL,
                UNIQUE($COLUMN_FAV_USER_ID, $COLUMN_FAV_MOVIE_KEY)
            )
        """.trimIndent()
        db.execSQL(createFavoritesTable)
    }

    private fun createReservationsTable(db: SQLiteDatabase) {
        val createReservationsTable = """
            CREATE TABLE IF NOT EXISTS $TABLE_RESERVATIONS (
                $COLUMN_RES_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_RES_TICKET_ID TEXT NOT NULL UNIQUE,
                $COLUMN_RES_USER_ID INTEGER NOT NULL,
                $COLUMN_RES_MOVIE_KEY TEXT NOT NULL,
                $COLUMN_RES_MOVIE_TITLE TEXT NOT NULL,
                $COLUMN_RES_CINEMA_NUMBER INTEGER NOT NULL,
                $COLUMN_RES_SHOW_DATE TEXT NOT NULL,
                $COLUMN_RES_SHOW_TIME TEXT NOT NULL,
                $COLUMN_RES_SELECTED_SEATS TEXT NOT NULL,
                $COLUMN_RES_PRICE_PER_SEAT REAL NOT NULL,
                $COLUMN_RES_TOTAL_AMOUNT REAL NOT NULL,
                $COLUMN_RES_PAYMENT_METHOD TEXT NOT NULL,
                $COLUMN_RES_STATUS TEXT NOT NULL,
                $COLUMN_RES_CREATED_AT TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createReservationsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            createFavoritesTable(db)
        }
        if (oldVersion < 3) {
            createReservationsTable(db)
        }
        if (oldVersion < 4) {
            createNotificationsTable(db)
        }
    }

    private fun createNotificationsTable(db: SQLiteDatabase) {
        val createNotificationsTable = """
            CREATE TABLE IF NOT EXISTS $TABLE_NOTIFICATIONS (
                $COLUMN_NOTIF_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NOTIF_USER_ID INTEGER NOT NULL,
                $COLUMN_NOTIF_TITLE TEXT NOT NULL,
                $COLUMN_NOTIF_MESSAGE TEXT NOT NULL,
                $COLUMN_NOTIF_TICKET_ID TEXT,
                $COLUMN_NOTIF_IS_READ INTEGER NOT NULL DEFAULT 0,
                $COLUMN_NOTIF_CREATED_AT TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createNotificationsTable)
    }

    fun insertUser(
        fullName: String,
        age: Int,
        email: String,
        mobileNumber: String,
        passwordHash: String,
        passwordSalt: String
    ): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FULL_NAME, fullName)
            put(COLUMN_AGE, age)
            put(COLUMN_EMAIL, email.trim().lowercase())
            put(COLUMN_MOBILE, mobileNumber)
            put(COLUMN_PASSWORD_HASH, passwordHash)
            put(COLUMN_PASSWORD_SALT, passwordSalt)
            put(COLUMN_CREATED_AT, getCurrentTimestamp())
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun findUserByEmail(email: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_EMAIL = ?",
            arrayOf(email.trim().lowercase()),
            null,
            null,
            null
        )

        var user: User? = null
        if (cursor != null && cursor.moveToFirst()) {
            user = User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                fullName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)),
                age = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                mobileNumber = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOBILE)),
                createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
            )
        }
        cursor?.close()
        return user
    }

    fun findUserById(id: Long): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        var user: User? = null
        if (cursor != null && cursor.moveToFirst()) {
            user = User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                fullName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULL_NAME)),
                age = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                mobileNumber = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MOBILE)),
                createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_AT))
            )
        }
        cursor?.close()
        return user
    }

    fun updateUser(id: Long, fullName: String, age: Int, email: String, mobileNumber: String): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FULL_NAME, fullName)
            put(COLUMN_AGE, age)
            put(COLUMN_EMAIL, email.trim().lowercase())
            put(COLUMN_MOBILE, mobileNumber)
        }
        return db.update(TABLE_USERS, values, "$COLUMN_ID = ?", arrayOf(id.toString())) > 0
    }

    fun getUserAuthInfo(email: String): Pair<String, String>? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_PASSWORD_HASH, COLUMN_PASSWORD_SALT),
            "$COLUMN_EMAIL = ?",
            arrayOf(email.trim().lowercase()),
            null,
            null,
            null
        )

        var authInfo: Pair<String, String>? = null
        if (cursor != null && cursor.moveToFirst()) {
            authInfo = Pair(
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD_HASH)),
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD_SALT))
            )
        }
        cursor?.close()
        return authInfo
    }

    private fun getCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }

    // --- Favorite Operations ---

    fun insertFavorite(userId: Long, movieKey: String, movieTitle: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_FAV_USER_ID, userId)
            put(COLUMN_FAV_MOVIE_KEY, movieKey)
            put(COLUMN_FAV_MOVIE_TITLE, movieTitle)
            put(COLUMN_FAV_SAVED_AT, getCurrentTimestamp())
        }
        return db.insertWithOnConflict(TABLE_FAVORITES, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun deleteFavorite(userId: Long, movieKey: String): Int {
        val db = writableDatabase
        return db.delete(
            TABLE_FAVORITES,
            "$COLUMN_FAV_USER_ID = ? AND $COLUMN_FAV_MOVIE_KEY = ?",
            arrayOf(userId.toString(), movieKey)
        )
    }

    fun isFavorite(userId: Long, movieKey: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_FAVORITES,
            arrayOf(COLUMN_FAV_ID),
            "$COLUMN_FAV_USER_ID = ? AND $COLUMN_FAV_MOVIE_KEY = ?",
            arrayOf(userId.toString(), movieKey),
            null,
            null,
            null
        )
        val exists = cursor != null && cursor.count > 0
        cursor?.close()
        return exists
    }

    fun getFavoriteKeysForUser(userId: Long): List<String> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_FAVORITES,
            arrayOf(COLUMN_FAV_MOVIE_KEY),
            "$COLUMN_FAV_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            null
        )

        val keys = mutableListOf<String>()
        if (cursor != null && cursor.moveToFirst()) {
            do {
                keys.add(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FAV_MOVIE_KEY)))
            } while (cursor.moveToNext())
        }
        cursor?.close()
        return keys
    }

    fun getFavoritesForUser(userId: Long): List<FavoriteRecord> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_FAVORITES,
            null,
            "$COLUMN_FAV_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "$COLUMN_FAV_SAVED_AT DESC"
        )

        val favorites = mutableListOf<FavoriteRecord>()
        if (cursor != null && cursor.moveToFirst()) {
            do {
                favorites.add(
                    FavoriteRecord(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_FAV_ID)),
                        userId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_FAV_USER_ID)),
                        movieKey = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FAV_MOVIE_KEY)),
                        movieTitle = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FAV_MOVIE_TITLE)),
                        savedAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FAV_SAVED_AT))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor?.close()
        return favorites
    }

    fun getReservedSeats(movieKey: String, cinemaNumber: Int, showDate: String, showTime: String): List<String> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_RESERVATIONS,
            arrayOf(COLUMN_RES_SELECTED_SEATS),
            "$COLUMN_RES_MOVIE_KEY = ? AND $COLUMN_RES_CINEMA_NUMBER = ? AND $COLUMN_RES_SHOW_DATE = ? AND $COLUMN_RES_SHOW_TIME = ? AND $COLUMN_RES_STATUS = ?",
            arrayOf(movieKey, cinemaNumber.toString(), showDate, showTime, "CONFIRMED"),
            null,
            null,
            null
        )

        val allSeats = mutableListOf<String>()
        if (cursor != null && cursor.moveToFirst()) {
            do {
                val seatString = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_SELECTED_SEATS))
                allSeats.addAll(seatString.split(",").filter { it.isNotEmpty() })
            } while (cursor.moveToNext())
        }
        cursor?.close()
        return allSeats
    }

    fun isTicketIdExists(ticketId: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_RESERVATIONS,
            arrayOf(COLUMN_RES_ID),
            "$COLUMN_RES_TICKET_ID = ?",
            arrayOf(ticketId),
            null,
            null,
            null
        )
        val exists = cursor != null && cursor.count > 0
        cursor?.close()
        return exists
    }

    fun saveConfirmedReservation(
        ticketId: String,
        userId: Long,
        movieKey: String,
        movieTitle: String,
        cinemaNumber: Int,
        showDate: String,
        showTime: String,
        selectedSeats: String,
        pricePerSeat: Double,
        totalAmount: Double,
        paymentMethod: String,
        status: String = "CONFIRMED"
    ): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        return try {
            // Internal safety re-check.
            val cursor = db.query(
                TABLE_RESERVATIONS,
                arrayOf(COLUMN_RES_SELECTED_SEATS),
                "$COLUMN_RES_MOVIE_KEY = ? AND $COLUMN_RES_CINEMA_NUMBER = ? AND $COLUMN_RES_SHOW_DATE = ? AND $COLUMN_RES_SHOW_TIME = ? AND $COLUMN_RES_STATUS = ?",
                arrayOf(movieKey, cinemaNumber.toString(), showDate, showTime, "CONFIRMED"),
                null, null, null
            )
            val alreadyTaken = mutableSetOf<String>()
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    alreadyTaken.addAll(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_SELECTED_SEATS)).split(","))
                } while (cursor.moveToNext())
            }
            cursor?.close()

            val requesting = selectedSeats.split(",").toSet()
            if (requesting.any { it in alreadyTaken }) {
                return false // Conflict detected inside transaction.
            }

            val resValues = ContentValues().apply {
                put(COLUMN_RES_TICKET_ID, ticketId)
                put(COLUMN_RES_USER_ID, userId)
                put(COLUMN_RES_MOVIE_KEY, movieKey)
                put(COLUMN_RES_MOVIE_TITLE, movieTitle)
                put(COLUMN_RES_CINEMA_NUMBER, cinemaNumber)
                put(COLUMN_RES_SHOW_DATE, showDate)
                put(COLUMN_RES_SHOW_TIME, showTime)
                put(COLUMN_RES_SELECTED_SEATS, selectedSeats)
                put(COLUMN_RES_PRICE_PER_SEAT, pricePerSeat)
                put(COLUMN_RES_TOTAL_AMOUNT, totalAmount)
                put(COLUMN_RES_PAYMENT_METHOD, paymentMethod)
                put(COLUMN_RES_STATUS, status)
                put(COLUMN_RES_CREATED_AT, getCurrentTimestamp())
            }
            val resId = db.insert(TABLE_RESERVATIONS, null, resValues)
            if (resId == -1L) throw Exception("Failed to insert reservation")

            val notifValues = ContentValues().apply {
                put(COLUMN_NOTIF_USER_ID, userId)
                put(COLUMN_NOTIF_TITLE, "Reservation Confirmed")
                put(COLUMN_NOTIF_MESSAGE, "Your booking for $movieTitle is confirmed. Ticket ID: $ticketId")
                put(COLUMN_NOTIF_TICKET_ID, ticketId)
                put(COLUMN_NOTIF_IS_READ, 0)
                put(COLUMN_NOTIF_CREATED_AT, getCurrentTimestamp())
            }
            val notifId = db.insert(TABLE_NOTIFICATIONS, null, notifValues)
            if (notifId == -1L) throw Exception("Failed to insert notification")

            db.setTransactionSuccessful() // Saves confirmed reservation and notification.
            true
        } catch (e: Exception) {
            false
        } finally {
            db.endTransaction()
        }
    }

    fun getReservationByTicketId(ticketId: String): TicketReservation? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_RESERVATIONS,
            null,
            "$COLUMN_RES_TICKET_ID = ?",
            arrayOf(ticketId),
            null,
            null,
            null
        )

        var reservation: TicketReservation? = null
        if (cursor != null && cursor.moveToFirst()) {
            reservation = TicketReservation(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_RES_ID)),
                ticketId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_TICKET_ID)),
                userId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_RES_USER_ID)),
                movieKey = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_MOVIE_KEY)),
                movieTitle = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_MOVIE_TITLE)),
                cinemaNumber = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_CINEMA_NUMBER)),
                showDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_SHOW_DATE)),
                showTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_SHOW_TIME)),
                selectedSeats = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_SELECTED_SEATS)).split(","),
                pricePerSeat = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RES_PRICE_PER_SEAT)),
                totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RES_TOTAL_AMOUNT)),
                paymentMethod = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_PAYMENT_METHOD)),
                status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_STATUS)),
                createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_CREATED_AT))
            )
        }
        cursor?.close()
        return reservation
    }

    fun getReservationsForUser(userId: Long): List<TicketReservation> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_RESERVATIONS,
            null,
            "$COLUMN_RES_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "$COLUMN_RES_CREATED_AT DESC"
        )

        val list = mutableListOf<TicketReservation>()
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(
                    TicketReservation(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_RES_ID)),
                        ticketId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_TICKET_ID)),
                        userId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_RES_USER_ID)),
                        movieKey = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_MOVIE_KEY)),
                        movieTitle = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_MOVIE_TITLE)),
                        cinemaNumber = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RES_CINEMA_NUMBER)),
                        showDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_SHOW_DATE)),
                        showTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_SHOW_TIME)),
                        selectedSeats = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_SELECTED_SEATS)).split(","),
                        pricePerSeat = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RES_PRICE_PER_SEAT)),
                        totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_RES_TOTAL_AMOUNT)),
                        paymentMethod = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_PAYMENT_METHOD)),
                        status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_STATUS)),
                        createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RES_CREATED_AT))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor?.close()
        return list
    }

    fun getNotificationsForUser(userId: Long): List<AppNotification> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NOTIFICATIONS,
            null,
            "$COLUMN_NOTIF_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "$COLUMN_NOTIF_CREATED_AT DESC"
        )

        val list = mutableListOf<AppNotification>()
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(
                    AppNotification(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_ID)),
                        userId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_USER_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TITLE)),
                        message = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_MESSAGE)),
                        ticketId = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_TICKET_ID)),
                        isRead = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_IS_READ)) == 1,
                        createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTIF_CREATED_AT))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor?.close()
        return list
    }

    fun getUnreadNotificationCount(userId: Long): Int {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_NOTIFICATIONS WHERE $COLUMN_NOTIF_USER_ID = ? AND $COLUMN_NOTIF_IS_READ = 0",
            arrayOf(userId.toString())
        )
        var count = 0
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor?.close()
        return count
    }

    fun markNotificationAsRead(notificationId: Long): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOTIF_IS_READ, 1)
        }
        return db.update(TABLE_NOTIFICATIONS, values, "$COLUMN_NOTIF_ID = ?", arrayOf(notificationId.toString())) > 0
    }

    fun markAllNotificationsAsRead(userId: Long): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOTIF_IS_READ, 1)
        }
        return db.update(TABLE_NOTIFICATIONS, values, "$COLUMN_NOTIF_USER_ID = ?", arrayOf(userId.toString())) > 0
    }
}
