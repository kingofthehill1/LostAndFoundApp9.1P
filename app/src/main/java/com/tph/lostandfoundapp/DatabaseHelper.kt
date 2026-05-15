package com.tph.lostandfoundapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "lost_found.db"

        // Version increased from 1 to 2 because Task 9.1P adds latitude and longitude.
        private const val DATABASE_VERSION = 2

        private const val TABLE_NAME = "lost_found_items"

        private const val COL_ID = "id"
        private const val COL_POST_TYPE = "post_type"
        private const val COL_NAME = "name"
        private const val COL_PHONE = "phone"
        private const val COL_DESCRIPTION = "description"
        private const val COL_ITEM_DATE = "item_date"
        private const val COL_LOCATION = "location"
        private const val COL_CATEGORY = "category"
        private const val COL_IMAGE_URI = "image_uri"
        private const val COL_CREATED_AT = "created_at"
        private const val COL_LATITUDE = "latitude"
        private const val COL_LONGITUDE = "longitude"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableQuery = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_POST_TYPE TEXT NOT NULL,
                $COL_NAME TEXT NOT NULL,
                $COL_PHONE TEXT NOT NULL,
                $COL_DESCRIPTION TEXT NOT NULL,
                $COL_ITEM_DATE TEXT NOT NULL,
                $COL_LOCATION TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_IMAGE_URI TEXT NOT NULL,
                $COL_CREATED_AT TEXT NOT NULL,
                $COL_LATITUDE REAL NOT NULL,
                $COL_LONGITUDE REAL NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun insertItem(
        postType: String,
        name: String,
        phone: String,
        description: String,
        itemDate: String,
        location: String,
        category: String,
        imageUri: String,
        latitude: Double,
        longitude: Double
    ): Boolean {
        val db = writableDatabase

        val currentTime = SimpleDateFormat(
            "dd/MM/yyyy hh:mm a",
            Locale.getDefault()
        ).format(Date())

        val values = ContentValues().apply {
            put(COL_POST_TYPE, postType)
            put(COL_NAME, name)
            put(COL_PHONE, phone)
            put(COL_DESCRIPTION, description)
            put(COL_ITEM_DATE, itemDate)
            put(COL_LOCATION, location)
            put(COL_CATEGORY, category)
            put(COL_IMAGE_URI, imageUri)
            put(COL_CREATED_AT, currentTime)
            put(COL_LATITUDE, latitude)
            put(COL_LONGITUDE, longitude)
        }

        val result = db.insert(TABLE_NAME, null, values)
        return result != -1L
    }

    fun getAllItems(): ArrayList<LostFoundItem> {
        val itemList = ArrayList<LostFoundItem>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_NAME ORDER BY $COL_ID DESC",
            null
        )

        if (cursor.moveToFirst()) {
            do {
                itemList.add(cursorToItem(cursor))
            } while (cursor.moveToNext())
        }

        cursor.close()
        return itemList
    }

    fun getItemsByCategory(category: String): ArrayList<LostFoundItem> {
        if (category == "All") {
            return getAllItems()
        }

        val itemList = ArrayList<LostFoundItem>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_NAME WHERE $COL_CATEGORY = ? ORDER BY $COL_ID DESC",
            arrayOf(category)
        )

        if (cursor.moveToFirst()) {
            do {
                itemList.add(cursorToItem(cursor))
            } while (cursor.moveToNext())
        }

        cursor.close()
        return itemList
    }

    fun getItemById(id: Int): LostFoundItem? {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_NAME WHERE $COL_ID = ?",
            arrayOf(id.toString())
        )

        val item = if (cursor.moveToFirst()) {
            cursorToItem(cursor)
        } else {
            null
        }

        cursor.close()
        return item
    }

    fun deleteItem(id: Int): Boolean {
        val db = writableDatabase

        val result = db.delete(
            TABLE_NAME,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )

        return result > 0
    }

    private fun cursorToItem(cursor: android.database.Cursor): LostFoundItem {
        return LostFoundItem(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
            postType = cursor.getString(cursor.getColumnIndexOrThrow(COL_POST_TYPE)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
            phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)),
            description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
            itemDate = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_DATE)),
            location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
            category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
            imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_URI)),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED_AT)),
            latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE)),
            longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE))
        )
    }
}