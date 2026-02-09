package com.example.posedetection.domain.usecase

import com.example.posedetection.data.model.PoseKeypoint
import com.example.posedetection.ml.PostureComparator

class ComparePoseUseCase(private val postureComparator: PostureComparator) {

    operator fun invoke(
        detectedKeypoints: List<PoseKeypoint>,
        expertKeypoints: List<PoseKeypoint>
    ): Result<PostureComparator.ComparisonResult> {
        return try {
            val result = postureComparator.comparePoses(detectedKeypoints, expertKeypoints)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
