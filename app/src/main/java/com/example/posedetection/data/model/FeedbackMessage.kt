package com.example.posedetection.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class FeedbackMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val message: String,
    val severity: FeedbackSeverity,
    val bodyPart: BodyPart,
    val timestamp: Long = System.currentTimeMillis(),
    val correctionAngle: Float? = null,
    val correctionDistance: Float? = null
) : Parcelable

enum class FeedbackSeverity {
    INFO,       // General guidance
    WARNING,    // Minor deviation
    CRITICAL    // Major form issue
}

enum class BodyPart {
    HEAD, NECK, SHOULDERS, SPINE, BACK,
    LEFT_ARM, RIGHT_ARM, LEFT_ELBOW, RIGHT_ELBOW,
    LEFT_WRIST, RIGHT_WRIST, HIPS, PELVIS,
    LEFT_LEG, RIGHT_LEG, LEFT_KNEE, RIGHT_KNEE,
    LEFT_ANKLE, RIGHT_ANKLE, FEET, FULL_BODY
}
