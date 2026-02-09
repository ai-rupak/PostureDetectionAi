package com.example.posedetection.data.local

import androidx.room.TypeConverter
import com.example.posedetection.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromKeypointList(value: List<PoseKeypoint>?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toKeypointList(value: String): List<PoseKeypoint> {
        val type = object : TypeToken<List<PoseKeypoint>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, type) ?: emptyList()
    }

    @TypeConverter
    fun fromDifficultyLevel(value: DifficultyLevel): String {
        return value.name
    }

    @TypeConverter
    fun toDifficultyLevel(value: String): DifficultyLevel {
        return DifficultyLevel.valueOf(value)
    }

    @TypeConverter
    fun fromPoseCategory(value: PoseCategory): String {
        return value.name
    }

    @TypeConverter
    fun toPoseCategory(value: String): PoseCategory {
        return PoseCategory.valueOf(value)
    }
}
