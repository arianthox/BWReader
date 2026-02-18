package com.globant.bwreader.data.repository.local.converters

import androidx.room.TypeConverter
import java.util.*

/**
 * @author darwin.algarin
 */
class DateConverter {
    @TypeConverter
    fun fromTimestamp(value: Long): Date {
        return Date(value)
    }

    @TypeConverter
    fun dateToTimestamp(date: Date): Long {
        return date.time
    }
}