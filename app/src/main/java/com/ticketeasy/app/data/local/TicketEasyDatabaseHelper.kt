package com.ticketeasy.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.ticketeasy.app.data.model.User
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TicketEasyDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ticketeasy.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_USERS = "users"
        private const val COLUMN_ID = "id"
        private const val COLUMN_FULL_NAME = "full_name"
        private const val COLUMN_AGE = "age"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_MOBILE = "mobile_number"
        private const val COLUMN_PASSWORD_HASH = "password_hash"
        private const val COLUMN_PASSWORD_SALT = "password_salt"
        private const val COLUMN_CREATED_AT = "created_at"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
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
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Implementation for future versions:
        // if (oldVersion < 2) { 
        //    db.execSQL("ALTER TABLE ...")
        // }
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
}
