package com.example.posedetection.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.posedetection.data.local.Converters
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "poses")
@TypeConverters(Converters::class)
data class Pose(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val difficulty: DifficultyLevel,
    val category: PoseCategory,
    val imageResourceId: Int = 0,
    val expertKeypoints: List<PoseKeypoint> = emptyList(),
    val instructions: List<String> = emptyList(),
    val commonMistakes: List<String> = emptyList(),
    val benefits: List<String> = emptyList(),
    val duration: Int = 30, // seconds
    val isSelected: Boolean = false
) : Parcelable

enum class DifficultyLevel {
    BEGINNER, INTERMEDIATE, ADVANCED
}

enum class PoseCategory {
    STANDING, SITTING, LYING, BALANCE, FLEXIBILITY, STRENGTH
}
