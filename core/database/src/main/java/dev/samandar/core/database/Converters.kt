package dev.samandar.core.database


import androidx.room.TypeConverter
import dev.samandar.core.model.NamozType

class Converters {

    @TypeConverter
    fun fromNamozType(namozType: NamozType?): String? {
        return namozType?.name
    }

    @TypeConverter
    fun toNamozType(value: String?): NamozType? {
        return value?.let { NamozType.valueOf(it) }
    }
}