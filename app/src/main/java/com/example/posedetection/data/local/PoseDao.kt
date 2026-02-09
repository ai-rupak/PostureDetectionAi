package com.example.posedetection.data.local

import androidx.room.*
import com.example.posedetection.data.model.Pose
import kotlinx.coroutines.flow.Flow

@Dao
interface PoseDao {
    @Query("SELECT * FROM poses ORDER BY name ASC")
    fun getAllPoses(): Flow<List<Pose>>

    @Query("SELECT * FROM poses WHERE id = :poseId")
    suspend fun getPoseById(poseId: String): Pose?

    @Query("SELECT * FROM poses WHERE category = :category")
    fun getPosesByCategory(category: String): Flow<List<Pose>>

    @Query("SELECT * FROM poses WHERE difficulty = :difficulty")
    fun getPosesByDifficulty(difficulty: String): Flow<List<Pose>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPose(pose: Pose)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoses(poses: List<Pose>)

    @Update
    suspend fun updatePose(pose: Pose)

    @Delete
    suspend fun deletePose(pose: Pose)

    @Query("DELETE FROM poses")
    suspend fun deleteAllPoses()
}
