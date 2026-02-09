package com.example.posedetection.domain.usecase

import android.graphics.Bitmap
import com.example.posedetection.data.model.PoseKeypoint
import com.example.posedetection.ml.PoseDetector

class DetectPoseUseCase(private val poseDetector: PoseDetector) {

    suspend operator fun invoke(bitmap: Bitmap, rotation: Int = 0): Result<List<PoseKeypoint>> {
        return try {
            val keypoints = poseDetector.detectPose(bitmap, rotation)
            Result.success(keypoints)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
