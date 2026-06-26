package com.example.myapplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "UserAppDB_Final_v4.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_USERS = "users"
        const val COLUMN_ID = "id"
        const val COLUMN_NAME = "name"
        const val COLUMN_EMAIL = "email"
        const val COLUMN_PASSWORD = "password"

        const val TABLE_ENTRIES = "entries"
        const val COLUMN_ENTRY_ID = "entry_id"
        const val COLUMN_USER_ID = "user_id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_DATE = "date"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createUsersTable = ("CREATE TABLE $TABLE_USERS (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_NAME TEXT, " +
                "$COLUMN_EMAIL TEXT UNIQUE, " +
                "$COLUMN_PASSWORD TEXT)")
        db?.execSQL(createUsersTable)

        val createEntriesTable = ("CREATE TABLE $TABLE_ENTRIES (" +
                "$COLUMN_ENTRY_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_USER_ID INTEGER, " +
                "$COLUMN_TITLE TEXT, " +
                "$COLUMN_DESCRIPTION TEXT, " +
                "$COLUMN_DATE TEXT, " +
                "FOREIGN KEY($COLUMN_USER_ID) REFERENCES $TABLE_USERS($COLUMN_ID))")
        db?.execSQL(createEntriesTable)
        
        seedData(db)
    }

    private fun seedData(db: SQLiteDatabase?) {
        val names = listOf("Harkirat", "Akshdeep", "Amit", "Sahib", "Lovi", "Ritvik", "Jass", "Harman")
        names.forEachIndexed { index, name ->
            val userId = index + 1
            // Insert User
            db?.execSQL("INSERT INTO $TABLE_USERS ($COLUMN_NAME, $COLUMN_EMAIL, $COLUMN_PASSWORD) VALUES ('$name', '${name.lowercase()}@example.com', 'pass123')")
            // Insert Entry
            db?.execSQL("INSERT INTO $TABLE_ENTRIES ($COLUMN_USER_ID, $COLUMN_TITLE, $COLUMN_DESCRIPTION, $COLUMN_DATE) " +
                    "VALUES ($userId, 'Welcome Entry', 'Hi, I am $name. This is my first entry.', '2023-10-27 10:00')")
        }
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_ENTRIES")
        onCreate(db)
    }

    fun registerUser(name: String, email: String, pass: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_NAME, name)
        values.put(COLUMN_EMAIL, email)
        values.put(COLUMN_PASSWORD, pass)
        val success = db.insert(TABLE_USERS, null, values)
        return success != -1L
    }

    fun checkUser(email: String, pass: String): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_ID FROM $TABLE_USERS WHERE $COLUMN_EMAIL=? AND $COLUMN_PASSWORD=?", arrayOf(email, pass))
        var id = -1
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0)
        }
        cursor.close()
        return id
    }

    fun updatePassword(userId: Int, newPass: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_PASSWORD, newPass)
        val count = db.update(TABLE_USERS, values, "$COLUMN_ID=?", arrayOf(userId.toString()))
        return count > 0
    }

    fun deleteAccount(userId: Int): Boolean {
        val db = this.writableDatabase
        db.delete(TABLE_ENTRIES, "$COLUMN_USER_ID=?", arrayOf(userId.toString()))
        val count = db.delete(TABLE_USERS, "$COLUMN_ID=?", arrayOf(userId.toString()))
        return count > 0
    }

    fun getUserEmail(userId: Int): String {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT $COLUMN_EMAIL FROM $TABLE_USERS WHERE $COLUMN_ID=?", arrayOf(userId.toString()))
        var email = "Unknown"
        if (cursor.moveToFirst()) {
            email = cursor.getString(0)
        }
        cursor.close()
        return email
    }

    fun addEntry(userId: Int, title: String, description: String, date: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_USER_ID, userId)
        values.put(COLUMN_TITLE, title)
        values.put(COLUMN_DESCRIPTION, description)
        values.put(COLUMN_DATE, date)
        val success = db.insert(TABLE_ENTRIES, null, values)
        return success != -1L
    }

    fun updateEntry(entryId: Int, title: String, description: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COLUMN_TITLE, title)
        values.put(COLUMN_DESCRIPTION, description)
        val count = db.update(TABLE_ENTRIES, values, "$COLUMN_ENTRY_ID=?", arrayOf(entryId.toString()))
        return count > 0
    }

    fun deleteEntry(entryId: Int): Boolean {
        val db = this.writableDatabase
        val count = db.delete(TABLE_ENTRIES, "$COLUMN_ENTRY_ID=?", arrayOf(entryId.toString()))
        return count > 0
    }

    fun getUserEntriesDetailed(userId: Int): List<Entry> {
        val list = mutableListOf<Entry>()
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_ENTRIES WHERE $COLUMN_USER_ID = ? ORDER BY $COLUMN_ENTRY_ID DESC"
        val cursor = db.rawQuery(query, arrayOf(userId.toString()))
        if (cursor.moveToFirst()) {
            do {
                val entry = Entry(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ENTRY_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
                )
                list.add(entry)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
    
    // Helper to see all entries (requested for the global "view entries" logic previously, 
    // though currently the UI shows per-user. If you want to see ALL names in ViewEntries, 
    // we need to use this or modify the ViewModel)
    fun getAllEntriesDetailed(): List<Entry> {
        val list = mutableListOf<Entry>()
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_ENTRIES ORDER BY $COLUMN_ENTRY_ID DESC"
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                val entry = Entry(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ENTRY_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
                )
                list.add(entry)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}

data class Entry(
    val id: Int,
    val userId: Int,
    val title: String,
    val description: String,
    val date: String
)