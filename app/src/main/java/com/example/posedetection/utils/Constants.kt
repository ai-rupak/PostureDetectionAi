package com.example.posedetection.utils

object Constants {
    // Camera
    const val CAMERA_PERMISSION_REQUEST_CODE = 100
    const val CAMERA_FACING = android.hardware.Camera.CameraInfo.CAMERA_FACING_FRONT

    // Pose Detection
    const val MIN_POSE_CONFIDENCE = 0.5f
    const val POSE_DETECTION_INTERVAL_MS = 100L

    // Feedback
    const val FEEDBACK_DISPLAY_DURATION_MS = 3000L
    const val MAX_FEEDBACK_MESSAGES = 5

    // Calibration
    const val CALIBRATION_COUNTDOWN_SECONDS = 3
    const val CALIBRATION_SAMPLES = 10

    // Storage
    const val PREFS_NAME = "pose_detection_prefs"
    const val DATABASE_NAME = "pose_detection_db"

    // Scoring Thresholds
    const val EXCELLENT_SCORE_THRESHOLD = 90f
    const val GOOD_SCORE_THRESHOLD = 75f
    const val FAIR_SCORE_THRESHOLD = 60f

    // UI
    const val ANIMATION_DURATION_MS = 300L
    const val SKELETON_LINE_WIDTH = 8f
    const val KEYPOINT_RADIUS = 12f
}
