package com.prometheus.promittere.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun toTaskStatus(value: String) = enumValueOf<TaskStatus>(value)

    @TypeConverter
    fun fromTaskStatus(value: TaskStatus) = value.name
}
