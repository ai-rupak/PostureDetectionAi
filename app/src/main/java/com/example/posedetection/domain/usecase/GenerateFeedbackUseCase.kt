package com.example.posedetection.domain.usecase

import com.example.posedetection.data.model.FeedbackMessage
import com.example.posedetection.data.model.PoseKeypoint
import com.example.posedetection.ml.FeedbackEngine
import com.example.posedetection.ml.PostureComparator

class GenerateFeedbackUseCase(
    private val feedbackEngine: FeedbackEngine,
    private val postureComparator: PostureComparator
) {

    operator fun invoke(
        detectedKeypoints: List<PoseKeypoint>,
        expertKeypoints: List<PoseKeypoint>,
        poseName: String
    ): Result<List<FeedbackMessage>> {
        return try {
            val comparisonResult = postureComparator.comparePoses(
                detectedKeypoints,
                expertKeypoints
            )

            val feedback = feedbackEngine.generateFeedback(
                detectedKeypoints,
                expertKeypoints,
                comparisonResult,
                poseName
            )

            Result.success(feedback)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
