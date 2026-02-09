package com.example.posedetection.ml

import android.graphics.Bitmap
import com.example.posedetection.data.model.KeypointType
import com.example.posedetection.data.model.Position3D
import com.example.posedetection.data.model.PoseKeypoint
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import kotlinx.coroutines.tasks.await
import timber.log.Timber

class PoseDetector(private val useAccurateModel: Boolean = true) {

    private val detector: PoseDetector = if (useAccurateModel) {
        // Accurate model - better accuracy, slower
        val options = AccuratePoseDetectorOptions.Builder()
            .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
            .build()
        PoseDetection.getClient(options)
    } else {
        // Base model - faster, less accurate
        val options = PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
            .build()
        PoseDetection.getClient(options)
    }

    suspend fun detectPose(bitmap: Bitmap, rotation: Int = 0): List<PoseKeypoint> {
        return try {
            val inputImage = InputImage.fromBitmap(bitmap, rotation)
            val pose = detector.process(inputImage).await()
            convertPoseToKeypoints(pose)
        } catch (e: Exception) {
            Timber.e(e, "Error detecting pose")
            emptyList()
        }
    }

    private fun convertPoseToKeypoints(pose: Pose): List<PoseKeypoint> {
        val keypoints = mutableListOf<PoseKeypoint>()

        pose.allPoseLandmarks.forEach { landmark ->
            val keypointType = mapLandmarkToKeypointType(landmark.landmarkType)
            if (keypointType != null) {
                // Get 3D position if available, otherwise use 2D position with z=0
                val position3D = landmark.position3D
                val position = if (position3D != null) {
                    Position3D(
                        x = position3D.x,
                        y = position3D.y,
                        z = position3D.z
                    )
                } else {
                    Position3D(
                        x = landmark.position.x,
                        y = landmark.position.y,
                        z = 0f
                    )
                }

                keypoints.add(
                    PoseKeypoint(
                        type = keypointType,
                        position = position,
                        confidence = landmark.inFrameLikelihood,
                        isVisible = landmark.inFrameLikelihood > 0.5f
                    )
                )
            }
        }

        return keypoints
    }

    private fun mapLandmarkToKeypointType(landmarkType: Int): KeypointType? {
        return when (landmarkType) {
            PoseLandmark.NOSE -> KeypointType.NOSE
            PoseLandmark.LEFT_EYE_INNER -> KeypointType.LEFT_EYE
            PoseLandmark.LEFT_EYE -> KeypointType.LEFT_EYE
            PoseLandmark.LEFT_EYE_OUTER -> KeypointType.LEFT_EYE
            PoseLandmark.RIGHT_EYE_INNER -> KeypointType.RIGHT_EYE
            PoseLandmark.RIGHT_EYE -> KeypointType.RIGHT_EYE
            PoseLandmark.RIGHT_EYE_OUTER -> KeypointType.RIGHT_EYE
            PoseLandmark.LEFT_EAR -> KeypointType.LEFT_EAR
            PoseLandmark.RIGHT_EAR -> KeypointType.RIGHT_EAR
            PoseLandmark.LEFT_MOUTH -> KeypointType.NOSE
            PoseLandmark.RIGHT_MOUTH -> KeypointType.NOSE
            PoseLandmark.LEFT_SHOULDER -> KeypointType.LEFT_SHOULDER
            PoseLandmark.RIGHT_SHOULDER -> KeypointType.RIGHT_SHOULDER
            PoseLandmark.LEFT_ELBOW -> KeypointType.LEFT_ELBOW
            PoseLandmark.RIGHT_ELBOW -> KeypointType.RIGHT_ELBOW
            PoseLandmark.LEFT_WRIST -> KeypointType.LEFT_WRIST
            PoseLandmark.RIGHT_WRIST -> KeypointType.RIGHT_WRIST
            PoseLandmark.LEFT_PINKY -> KeypointType.LEFT_WRIST
            PoseLandmark.RIGHT_PINKY -> KeypointType.RIGHT_WRIST
            PoseLandmark.LEFT_INDEX -> KeypointType.LEFT_WRIST
            PoseLandmark.RIGHT_INDEX -> KeypointType.RIGHT_WRIST
            PoseLandmark.LEFT_THUMB -> KeypointType.LEFT_WRIST
            PoseLandmark.RIGHT_THUMB -> KeypointType.RIGHT_WRIST
            PoseLandmark.LEFT_HIP -> KeypointType.LEFT_HIP
            PoseLandmark.RIGHT_HIP -> KeypointType.RIGHT_HIP
            PoseLandmark.LEFT_KNEE -> KeypointType.LEFT_KNEE
            PoseLandmark.RIGHT_KNEE -> KeypointType.RIGHT_KNEE
            PoseLandmark.LEFT_ANKLE -> KeypointType.LEFT_ANKLE
            PoseLandmark.RIGHT_ANKLE -> KeypointType.RIGHT_ANKLE
            PoseLandmark.LEFT_HEEL -> KeypointType.LEFT_ANKLE
            PoseLandmark.RIGHT_HEEL -> KeypointType.RIGHT_ANKLE
            PoseLandmark.LEFT_FOOT_INDEX -> KeypointType.LEFT_ANKLE
            PoseLandmark.RIGHT_FOOT_INDEX -> KeypointType.RIGHT_ANKLE
            else -> null
        }
    }

    fun close() {
        detector.close()
    }
}
