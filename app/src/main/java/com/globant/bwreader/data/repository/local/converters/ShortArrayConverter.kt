package com.globant.bwreader.data.repository.local.converters

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type


/**
 * @author darwin.algarin
 */
class ShortArrayConverter {
    @TypeConverter
    fun fromShortArray(value: ShortArray): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun stringToShortArray(value: String): ShortArray {
        val listType: Type = object : TypeToken<ShortArray>() {}.type
        return Gson().fromJson(value, listType)
    }
}