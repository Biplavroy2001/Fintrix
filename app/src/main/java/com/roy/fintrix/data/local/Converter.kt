package com.roy.fintrix.data.local

/**
 * created by ROY on 10/08/25
 */

import androidx.room.TypeConverter
import java.util.Date
/**
 * A collection of type converters for Room database to handle Date/Long conversions.
 *
 * This class provides conversion methods between [Date] objects and their timestamp representations
 * (stored as [Long] values in the database). Room will automatically use these converters
 * when dealing with Date fields in your entities.
 */
class Converters {
    /**
     * Converts a timestamp (Long value) from the database into a Date object.
     *
     * @param value The timestamp value from the database, can be null
     * @return The corresponding Date object if value is not null, otherwise null
     */
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }
    /**
     * Converts a Date object into a timestamp (Long value) for database storage.
     *
     * @param date The Date object to convert, can be null
     * @return The timestamp representation (milliseconds since epoch) if date is not null, otherwise null
     */
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}