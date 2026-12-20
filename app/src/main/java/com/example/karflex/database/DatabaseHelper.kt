package com.example.karflex.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.karflex.model.Rental
import com.example.karflex.model.RentalWithVehicle
import com.example.karflex.model.User
import com.example.karflex.model.Vehicle
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "Karflex.db"
        private const val DATABASE_VERSION = 1

        // Table Users
        const val TABLE_USERS = "Users"
        const val COLUMN_USER_ID = "UserID"
        const val COLUMN_USERNAME = "Username"
        const val COLUMN_PASSWORD = "Password"
        const val COLUMN_PHONE_NUMBER = "PhoneNumber"

        // Table Vehicle
        const val TABLE_VEHICLE = "Vehicle"
        const val COLUMN_VEHICLE_ID = "VehicleID"
        const val COLUMN_MODEL_NAME = "ModelName"
        const val COLUMN_TYPE = "Type"
        const val COLUMN_BRAND = "Brand"
        const val COLUMN_PRICE_PER_DAY = "PricePerDay"
        const val COLUMN_TRANSMISSION = "Transmission"
        const val COLUMN_IMAGE = "Image"
        const val COLUMN_DESCRIPTION = "Description"

        // Table Rentals
        const val TABLE_RENTALS = "Rentals"
        const val COLUMN_RENTAL_ID = "RentalID"
        const val COLUMN_RENTAL_VEHICLE_ID = "VehicleID"
        const val COLUMN_RENTAL_USER_ID = "UserID"
        const val COLUMN_DURATION = "Duration"
        const val COLUMN_START_DATE = "StartDate"
        const val COLUMN_STATUS = "Status"

        const val STATUS_ACTIVE = "Active"
        const val STATUS_COMPLETED = "Completed"

        // Default dummy account
        const val DEFAULT_USERNAME = "admin"
        const val DEFAULT_PASSWORD = "admin123"
        const val DEFAULT_PHONE_NUMBER = "081234567890"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USERNAME TEXT UNIQUE NOT NULL,
                $COLUMN_PASSWORD TEXT NOT NULL,
                $COLUMN_PHONE_NUMBER TEXT
            )
        """.trimIndent()

        val createVehicleTable = """
            CREATE TABLE $TABLE_VEHICLE (
                $COLUMN_VEHICLE_ID INTEGER PRIMARY KEY,
                $COLUMN_MODEL_NAME TEXT NOT NULL,
                $COLUMN_TYPE TEXT,
                $COLUMN_BRAND TEXT,
                $COLUMN_PRICE_PER_DAY INTEGER NOT NULL,
                $COLUMN_TRANSMISSION TEXT,
                $COLUMN_IMAGE TEXT,
                $COLUMN_DESCRIPTION TEXT
            )
        """.trimIndent()

        val createRentalsTable = """
            CREATE TABLE $TABLE_RENTALS (
                $COLUMN_RENTAL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_RENTAL_VEHICLE_ID INTEGER NOT NULL,
                $COLUMN_RENTAL_USER_ID INTEGER NOT NULL,
                $COLUMN_DURATION INTEGER NOT NULL,
                $COLUMN_START_DATE TEXT NOT NULL,
                $COLUMN_STATUS TEXT NOT NULL,
                FOREIGN KEY($COLUMN_RENTAL_VEHICLE_ID) REFERENCES $TABLE_VEHICLE($COLUMN_VEHICLE_ID),
                FOREIGN KEY($COLUMN_RENTAL_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID)
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createVehicleTable)
        db.execSQL(createRentalsTable)

        insertDefaultUser(db)
    }

    private fun insertDefaultUser(db: SQLiteDatabase) {
        val values = ContentValues().apply {
            put(COLUMN_USERNAME, DEFAULT_USERNAME)
            put(COLUMN_PASSWORD, DEFAULT_PASSWORD)
            put(COLUMN_PHONE_NUMBER, DEFAULT_PHONE_NUMBER)
        }
        db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun ensureDefaultUser() {
        if (!isUsernameExists(DEFAULT_USERNAME)) {
            insertDefaultUser(writableDatabase)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RENTALS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_VEHICLE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // ==========================================
    // USER CRUD OPERATIONS
    // ==========================================

    fun isUsernameExists(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_ID),
            "$COLUMN_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun registerUser(user: User): Long {
        if (isUsernameExists(user.username)) {
            return -1L // Username already exists
        }
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USERNAME, user.username)
            put(COLUMN_PASSWORD, user.password)
            put(COLUMN_PHONE_NUMBER, user.phoneNumber)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun registerUser(username: String, password: String, phoneNumber: String): Long {
        return registerUser(User(username = username, password = password, phoneNumber = phoneNumber))
    }

    fun loginUser(username: String, password: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$COLUMN_USERNAME = ? AND $COLUMN_PASSWORD = ?",
            arrayOf(username, password),
            null, null, null
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = extractUserFromCursor(cursor)
        }
        cursor.close()
        return user
    }

    private fun extractUserFromCursor(cursor: Cursor): User {
        val userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID))
        val username = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME))
        val password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD))
        val phoneNumber = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE_NUMBER)) ?: ""
        return User(userId, username, password, phoneNumber)
    }

    // ==========================================
    // VEHICLE CRUD OPERATIONS
    // ==========================================

    fun insertOrUpdateVehicle(vehicle: Vehicle): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_VEHICLE_ID, vehicle.vehicleId)
            put(COLUMN_MODEL_NAME, vehicle.modelName)
            put(COLUMN_TYPE, vehicle.type)
            put(COLUMN_BRAND, vehicle.brand)
            put(COLUMN_PRICE_PER_DAY, vehicle.pricePerDay)
            put(COLUMN_TRANSMISSION, vehicle.transmission)
            put(COLUMN_IMAGE, vehicle.image)
            put(COLUMN_DESCRIPTION, vehicle.description)
        }
        val rowsUpdated = db.update(
            TABLE_VEHICLE,
            values,
            "$COLUMN_VEHICLE_ID = ?",
            arrayOf(vehicle.vehicleId.toString())
        )
        return if (rowsUpdated > 0) {
            vehicle.vehicleId.toLong()
        } else {
            db.insert(TABLE_VEHICLE, null, values)
        }
    }

    fun insertOrUpdateVehicles(vehicles: List<Vehicle>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            for (vehicle in vehicles) {
                insertOrUpdateVehicle(vehicle)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun insertVehicleFromJson(jsonObject: JSONObject): Long {
        val vehicleId = when {
            jsonObject.has("id") -> jsonObject.getInt("id")
            jsonObject.has("vehicleId") -> jsonObject.getInt("vehicleId")
            jsonObject.has("VehicleID") -> jsonObject.getInt("VehicleID")
            else -> 0
        }

        val modelName = when {
            jsonObject.has("model_name") -> jsonObject.getString("model_name")
            jsonObject.has("modelName") -> jsonObject.getString("modelName")
            jsonObject.has("ModelName") -> jsonObject.getString("ModelName")
            else -> ""
        }

        val type = when {
            jsonObject.has("type") -> jsonObject.getString("type")
            jsonObject.has("Type") -> jsonObject.getString("Type")
            else -> ""
        }

        val brand = when {
            jsonObject.has("brand") -> jsonObject.getString("brand")
            jsonObject.has("Brand") -> jsonObject.getString("Brand")
            else -> ""
        }

        val pricePerDay = when {
            jsonObject.has("price_per_day") -> jsonObject.getInt("price_per_day")
            jsonObject.has("pricePerDay") -> jsonObject.getInt("pricePerDay")
            jsonObject.has("PricePerDay") -> jsonObject.getInt("PricePerDay")
            else -> 0
        }

        val transmission = when {
            jsonObject.has("transmission") -> jsonObject.getString("transmission")
            jsonObject.has("Transmission") -> jsonObject.getString("Transmission")
            else -> ""
        }

        val image = when {
            jsonObject.has("image_url") -> jsonObject.getString("image_url")
            jsonObject.has("image") -> jsonObject.getString("image")
            jsonObject.has("Image") -> jsonObject.getString("Image")
            else -> ""
        }

        val description = when {
            jsonObject.has("description") -> jsonObject.getString("description")
            jsonObject.has("Description") -> jsonObject.getString("Description")
            else -> ""
        }

        val vehicle = Vehicle(vehicleId, modelName, type, brand, pricePerDay, transmission, image, description)
        return insertOrUpdateVehicle(vehicle)
    }

    fun insertVehiclesFromJsonArray(jsonArray: JSONArray) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                insertVehicleFromJson(jsonObject)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getAllVehicles(): List<Vehicle> {
        val list = mutableListOf<Vehicle>()
        val db = readableDatabase
        val cursor = db.query(TABLE_VEHICLE, null, null, null, null, null, "$COLUMN_MODEL_NAME ASC")
        while (cursor.moveToNext()) {
            list.add(extractVehicleFromCursor(cursor))
        }
        cursor.close()
        return list
    }

    fun getVehicleById(vehicleId: Int): Vehicle? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_VEHICLE,
            null,
            "$COLUMN_VEHICLE_ID = ?",
            arrayOf(vehicleId.toString()),
            null, null, null
        )
        var vehicle: Vehicle? = null
        if (cursor.moveToFirst()) {
            vehicle = extractVehicleFromCursor(cursor)
        }
        cursor.close()
        return vehicle
    }

    private fun extractVehicleFromCursor(cursor: Cursor): Vehicle {
        val vehicleId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VEHICLE_ID))
        val modelName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MODEL_NAME))
        val type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)) ?: ""
        val brand = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BRAND)) ?: ""
        val pricePerDay = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRICE_PER_DAY))
        val transmission = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TRANSMISSION)) ?: ""
        val image = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE)) ?: ""
        val description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)) ?: ""
        return Vehicle(vehicleId, modelName, type, brand, pricePerDay, transmission, image, description)
    }

    // ==========================================
    // RENTAL CRUD OPERATIONS & AUTOMATIC EXPIRATION
    // ==========================================

    fun getTodayDateFormatted(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun isVehicleActive(vehicleId: Int): Boolean {
        checkAndUpdateExpiredRentals()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_RENTALS,
            arrayOf(COLUMN_RENTAL_ID),
            "$COLUMN_RENTAL_VEHICLE_ID = ? AND $COLUMN_STATUS = ?",
            arrayOf(vehicleId.toString(), STATUS_ACTIVE),
            null, null, null
        )
        val isActive = cursor.count > 0
        cursor.close()
        return isActive
    }

    fun insertRental(rental: Rental): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_RENTAL_VEHICLE_ID, rental.vehicleId)
            put(COLUMN_RENTAL_USER_ID, rental.userId)
            put(COLUMN_DURATION, rental.duration)
            put(COLUMN_START_DATE, rental.startDate.ifEmpty { getTodayDateFormatted() })
            put(COLUMN_STATUS, rental.status.ifEmpty { STATUS_ACTIVE })
        }
        return db.insert(TABLE_RENTALS, null, values)
    }

    fun insertRental(vehicleId: Int, userId: Int, duration: Int, startDate: String = getTodayDateFormatted()): Long {
        return insertRental(
            Rental(
                vehicleId = vehicleId,
                userId = userId,
                duration = duration,
                startDate = startDate,
                status = STATUS_ACTIVE
            )
        )
    }

    fun updateRentalDuration(rentalId: Int, newDuration: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_DURATION, newDuration)
        }
        val rowsUpdated = db.update(TABLE_RENTALS, values, "$COLUMN_RENTAL_ID = ?", arrayOf(rentalId.toString()))
        checkAndUpdateExpiredRentals()
        return rowsUpdated > 0
    }

    fun deleteRental(rentalId: Int): Boolean {
        val db = writableDatabase
        val rowsDeleted = db.delete(TABLE_RENTALS, "$COLUMN_RENTAL_ID = ?", arrayOf(rentalId.toString()))
        return rowsDeleted > 0
    }

    fun getActiveRentals(userId: Int): List<RentalWithVehicle> {
        checkAndUpdateExpiredRentals()
        val list = mutableListOf<RentalWithVehicle>()
        val db = readableDatabase

        val query = """
            SELECT r.*, v.* 
            FROM $TABLE_RENTALS r
            JOIN $TABLE_VEHICLE v ON r.$COLUMN_RENTAL_VEHICLE_ID = v.$COLUMN_VEHICLE_ID
            WHERE r.$COLUMN_RENTAL_USER_ID = ? AND r.$COLUMN_STATUS = ?
            ORDER BY r.$COLUMN_RENTAL_ID DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(userId.toString(), STATUS_ACTIVE))
        while (cursor.moveToNext()) {
            val rental = extractRentalFromCursor(cursor)
            val vehicle = extractVehicleFromCursor(cursor)
            list.add(RentalWithVehicle(rental, vehicle))
        }
        cursor.close()
        return list
    }

    fun getRentalHistory(userId: Int, queryModelName: String? = null): List<RentalWithVehicle> {
        checkAndUpdateExpiredRentals()
        val list = mutableListOf<RentalWithVehicle>()
        val db = readableDatabase

        val selectionArgs = mutableListOf<String>()
        selectionArgs.add(userId.toString())

        var whereClause = "r.$COLUMN_RENTAL_USER_ID = ?"

        if (!queryModelName.isNullOrBlank()) {
            whereClause += " AND v.$COLUMN_MODEL_NAME LIKE ?"
            selectionArgs.add("%$queryModelName%")
        }

        val query = """
            SELECT r.*, v.* 
            FROM $TABLE_RENTALS r
            JOIN $TABLE_VEHICLE v ON r.$COLUMN_RENTAL_VEHICLE_ID = v.$COLUMN_VEHICLE_ID
            WHERE $whereClause
            ORDER BY r.$COLUMN_RENTAL_ID DESC
        """.trimIndent()

        val cursor = db.rawQuery(query, selectionArgs.toTypedArray())
        while (cursor.moveToNext()) {
            val rental = extractRentalFromCursor(cursor)
            val vehicle = extractVehicleFromCursor(cursor)
            list.add(RentalWithVehicle(rental, vehicle))
        }
        cursor.close()
        return list
    }

    fun checkAndUpdateExpiredRentals() {
        val db = writableDatabase
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = sdf.format(Date())
        val todayDate = sdf.parse(todayStr) ?: return

        val cursor = db.query(
            TABLE_RENTALS,
            arrayOf(COLUMN_RENTAL_ID, COLUMN_START_DATE, COLUMN_DURATION),
            "$COLUMN_STATUS = ?",
            arrayOf(STATUS_ACTIVE),
            null, null, null
        )

        val expiredRentalIds = mutableListOf<Int>()

        while (cursor.moveToNext()) {
            val rentalId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RENTAL_ID))
            val startDateStr = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_START_DATE))
            val duration = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DURATION))

            try {
                val startDate = sdf.parse(startDateStr)
                if (startDate != null) {
                    val cal = Calendar.getInstance()
                    cal.time = startDate
                    cal.add(Calendar.DAY_OF_MONTH, duration)
                    val endDate = cal.time

                    // If today date is equal to or past endDate, update to completed
                    if (!todayDate.before(endDate)) {
                        expiredRentalIds.add(rentalId)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        cursor.close()

        if (expiredRentalIds.isNotEmpty()) {
            val values = ContentValues().apply {
                put(COLUMN_STATUS, STATUS_COMPLETED)
            }
            db.beginTransaction()
            try {
                for (id in expiredRentalIds) {
                    db.update(TABLE_RENTALS, values, "$COLUMN_RENTAL_ID = ?", arrayOf(id.toString()))
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }
    }

    private fun extractRentalFromCursor(cursor: Cursor): Rental {
        val rentalId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RENTAL_ID))
        val vehicleId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RENTAL_VEHICLE_ID))
        val userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RENTAL_USER_ID))
        val duration = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DURATION))
        val startDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_START_DATE))
        val status = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS))
        return Rental(rentalId, vehicleId, userId, duration, startDate, status)
    }
}
