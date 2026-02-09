package com.example.posedetection.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class CalibrationData(
    val userId: String,
    val height: Float, // in cm
    val armSpan: Float, // in cm
    val shoulderWidth: Float, // in cm
    val legLength: Float, // in cm
    val cameraDistance: Float, // in cm
    val cameraAngle: Float, // in degrees
    val timestamp: Long = System.currentTimeMillis(),
    val isCalibrated: Boolean = false
) : Parcelable {
    companion object {
        fun default() = CalibrationData(
            userId = "",
            height = 170f,
            armSpan = 170f,
            shoulderWidth = 45f,
            legLength = 90f,
            cameraDistance = 200f,
            cameraAngle = 0f,
            isCalibrated = false
        )
    }
}
