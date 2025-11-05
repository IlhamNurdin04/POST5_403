package com.example.post5_403



import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromString(value: String): List<String> {
        if (value.isEmpty()) return emptyList()
        return value.split("|||")
    }

    @TypeConverter
    fun listToString(list: List<String>): String {
        return list.joinToString("|||")
    }
}
