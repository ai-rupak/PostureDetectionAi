package com.example.posedetection.domain.model

import com.example.posedetection.data.model.FeedbackMessage
import com.example.posedetection.data.model.PoseKeypoint

data class PoseAnalysisResult(
    val detectedKeypoints: List<PoseKeypoint>,
    val feedbackMessages: List<FeedbackMessage>,
    val overallScore: Float, // 0-100
    val alignmentScore: Float, // 0-100
    val stabilityScore: Float, // 0-100
    val isCorrectPose: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val processingTimeMs: Long = 0
) {
    companion object {
        fun empty() = PoseAnalysisResult(
            detectedKeypoints = emptyList(),
            feedbackMessages = emptyList(),
            overallScore = 0f,
            alignmentScore = 0f,
            stabilityScore = 0f,
            isCorrectPose = false
        )
    }
}
