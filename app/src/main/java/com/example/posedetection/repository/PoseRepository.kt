package com.example.posedetection.repository

import com.example.posedetection.data.model.Pose
import com.example.posedetection.data.model.PoseCategory
import com.example.posedetection.data.model.DifficultyLevel
import kotlinx.coroutines.flow.Flow

interface PoseRepository {
    fun getAllPoses(): Flow<List<Pose>>
    suspend fun getPoseById(poseId: String): Pose?
    fun getPosesByCategory(category: PoseCategory): Flow<List<Pose>>
    fun getPosesByDifficulty(difficulty: DifficultyLevel): Flow<List<Pose>>
    suspend fun insertPose(pose: Pose)
    suspend fun insertPoses(poses: List<Pose>)
    suspend fun updatePose(pose: Pose)
    suspend fun deletePose(pose: Pose)
    suspend fun initializeDefaultPoses()
}
