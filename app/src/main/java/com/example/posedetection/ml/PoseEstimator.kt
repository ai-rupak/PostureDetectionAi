package com.example.posedetection.ml

import android.graphics.Bitmap
import com.example.posedetection.data.model.Pose
import com.example.posedetection.domain.model.PoseAnalysisResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

class PoseEstimator(
    private val poseDetector: PoseDetector,
    private val postureComparator: PostureComparator,
    private val feedbackEngine: FeedbackEngine
) {

    suspend fun analyzePose(bitmap: Bitmap, targetPose: Pose): PoseAnalysisResult {
        return withContext(Dispatchers.Default) {
            val startTime = System.currentTimeMillis()

            try {
                // Step 1: Detect pose keypoints
                val detectedKeypoints = poseDetector.detectPose(bitmap)

                if (detectedKeypoints.isEmpty()) {
                    Timber.w("No pose detected in frame")
                    return@withContext PoseAnalysisResult.empty()
                }

                // Step 2: Compare with expert pose
                val comparisonResult = postureComparator.comparePoses(
                    detectedKeypoints,
                    targetPose.expertKeypoints
                )

                // Step 3: Generate feedback
                val feedbackMessages = feedbackEngine.generateFeedback(
                    detectedKeypoints,
                    targetPose.expertKeypoints,
                    comparisonResult,
                    targetPose.name
                )

                // Step 4: Determine if pose is correct
                val isCorrectPose = comparisonResult.overallSimilarity >= 75f

                val processingTime = System.currentTimeMillis() - startTime

                PoseAnalysisResult(
                    detectedKeypoints = detectedKeypoints,
                    feedbackMessages = feedbackMessages,
                    overallScore = comparisonResult.overallSimilarity,
                    alignmentScore = comparisonResult.alignmentScore,
                    stabilityScore = comparisonResult.stabilityScore,
                    isCorrectPose = isCorrectPose,
                    processingTimeMs = processingTime
                )
            } catch (e: Exception) {
                Timber.e(e, "Error analyzing pose")
                PoseAnalysisResult.empty()
            }
        }
    }

    fun release() {
        poseDetector.close()
    }
}
