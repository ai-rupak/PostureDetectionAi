package com.example.posedetection.ml

import com.example.posedetection.data.model.KeypointType
import com.example.posedetection.data.model.PoseKeypoint
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

class PostureComparator {

    companion object {
        private const val ANGLE_THRESHOLD = 15f // degrees
        private const val DISTANCE_THRESHOLD = 0.15f // normalized distance
        private const val VISIBILITY_THRESHOLD = 0.5f
    }

    /**
     * Data class to hold the result of pose comparison
     */
    data class ComparisonResult(
        val overallSimilarity: Float,
        val alignmentScore: Float,
        val stabilityScore: Float,
        val angleDeviations: Map<String, Float>,
        val keypointDeviations: Map<KeypointType, Float>
    )

    /**
     * Data class to hold angle comparison information
     */
    data class AngleComparison(
        val name: String,
        val point1: KeypointType,
        val point2: KeypointType,
        val point3: KeypointType
    )

    /**
     * Compare two poses and return a detailed ComparisonResult
     */
    fun comparePoses(
        referencePose: List<PoseKeypoint>,
        currentPose: List<PoseKeypoint>
    ): ComparisonResult {
        if (referencePose.isEmpty() || currentPose.isEmpty()) {
            return ComparisonResult(0f, 0f, 0f, emptyMap(), emptyMap())
        }

        // Calculate angle similarities and deviations
        val angleInfo = calculateAngleSimilarity(referencePose, currentPose)
        val angleSimilarity = angleInfo.first
        val angleDeviations = angleInfo.second

        // Calculate position similarities and deviations
        val positionInfo = calculatePositionSimilarity(referencePose, currentPose)
        val positionSimilarity = positionInfo.first
        val keypointDeviations = positionInfo.second

        // Alignment score based on torso orientation
        val alignmentScore = calculateAlignmentScore(referencePose, currentPose)

        // Stability score based on keypoint visibility and positioning
        val stabilityScore = calculateStabilityScore(currentPose)

        // Weighted average (angles are more important than absolute positions)
        val overallSimilarity = (angleSimilarity * 0.7f + positionSimilarity * 0.3f)

        return ComparisonResult(
            overallSimilarity = overallSimilarity,
            alignmentScore = alignmentScore,
            stabilityScore = stabilityScore,
            angleDeviations = angleDeviations,
            keypointDeviations = keypointDeviations
        )
    }

    /**
     * Calculate angle similarity and return both score and deviations
     */
    private fun calculateAngleSimilarity(
        referencePose: List<PoseKeypoint>,
        currentPose: List<PoseKeypoint>
    ): Pair<Float, Map<String, Float>> {
        val angleComparisons = listOf(
            AngleComparison("left_elbow", KeypointType.LEFT_SHOULDER, KeypointType.LEFT_ELBOW, KeypointType.LEFT_WRIST),
            AngleComparison("right_elbow", KeypointType.RIGHT_SHOULDER, KeypointType.RIGHT_ELBOW, KeypointType.RIGHT_WRIST),
            AngleComparison("left_shoulder", KeypointType.LEFT_ELBOW, KeypointType.LEFT_SHOULDER, KeypointType.LEFT_HIP),
            AngleComparison("right_shoulder", KeypointType.RIGHT_ELBOW, KeypointType.RIGHT_SHOULDER, KeypointType.RIGHT_HIP),
            AngleComparison("left_knee", KeypointType.LEFT_HIP, KeypointType.LEFT_KNEE, KeypointType.LEFT_ANKLE),
            AngleComparison("right_knee", KeypointType.RIGHT_HIP, KeypointType.RIGHT_KNEE, KeypointType.RIGHT_ANKLE)
        )

        var totalSimilarity = 0f
        var validComparisons = 0
        val deviations = mutableMapOf<String, Float>()

        angleComparisons.forEach { comparison ->
            val refAngle = calculateAngle(
                referencePose,
                comparison.point1,
                comparison.point2,
                comparison.point3
            )

            val currAngle = calculateAngle(
                currentPose,
                comparison.point1,
                comparison.point2,
                comparison.point3
            )

            if (refAngle != null && currAngle != null) {
                val angleDiff = abs(refAngle - currAngle)
                deviations[comparison.name] = angleDiff
                
                val similarity = (1f - (angleDiff / 180f)).coerceIn(0f, 1f)
                totalSimilarity += similarity
                validComparisons++
            }
        }

        val score = if (validComparisons > 0) {
            (totalSimilarity / validComparisons) * 100f
        } else {
            0f
        }

        return Pair(score, deviations)
    }

    /**
     * Calculate position similarity and return both score and deviations
     */
    private fun calculatePositionSimilarity(
        referencePose: List<PoseKeypoint>,
        currentPose: List<PoseKeypoint>
    ): Pair<Float, Map<KeypointType, Float>> {
        val refNormalized = normalizeKeypoints(referencePose)
        val currNormalized = normalizeKeypoints(currentPose)

        if (refNormalized.isEmpty() || currNormalized.isEmpty()) {
            return Pair(0f, emptyMap())
        }

        var totalSimilarity = 0f
        var validComparisons = 0
        val deviations = mutableMapOf<KeypointType, Float>()

        refNormalized.forEach { refKeypoint ->
            val currKeypoint = currNormalized.find { it.type == refKeypoint.type }

            if (currKeypoint != null &&
                refKeypoint.isVisible &&
                currKeypoint.isVisible) {

                val distance = calculateDistance(
                    refKeypoint.position.x,
                    refKeypoint.position.y,
                    currKeypoint.position.x,
                    currKeypoint.position.y
                )

                deviations[refKeypoint.type] = distance
                
                val similarity = (1f - (distance / DISTANCE_THRESHOLD)).coerceIn(0f, 1f)
                totalSimilarity += similarity
                validComparisons++
            }
        }

        val score = if (validComparisons > 0) {
            (totalSimilarity / validComparisons) * 100f
        } else {
            0f
        }

        return Pair(score, deviations)
    }

    private fun calculateAlignmentScore(
        referencePose: List<PoseKeypoint>,
        currentPose: List<PoseKeypoint>
    ): Float {
        // Simplified alignment check based on shoulders and hips
        val refLeftShoulder = referencePose.find { it.type == KeypointType.LEFT_SHOULDER }
        val refRightShoulder = referencePose.find { it.type == KeypointType.RIGHT_SHOULDER }
        val currLeftShoulder = currentPose.find { it.type == KeypointType.LEFT_SHOULDER }
        val currRightShoulder = currentPose.find { it.type == KeypointType.RIGHT_SHOULDER }

        if (refLeftShoulder != null && refRightShoulder != null && 
            currLeftShoulder != null && currRightShoulder != null) {
            
            val refShoulderAngle = atan2(
                refRightShoulder.position.y - refLeftShoulder.position.y,
                refRightShoulder.position.x - refLeftShoulder.position.x
            )
            
            val currShoulderAngle = atan2(
                currRightShoulder.position.y - currLeftShoulder.position.y,
                currRightShoulder.position.x - currLeftShoulder.position.x
            )
            
            val angleDiff = abs(Math.toDegrees((currShoulderAngle - refShoulderAngle).toDouble())).toFloat()
            return (100f - (angleDiff * 2)).coerceIn(0f, 100f)
        }
        
        return 50f
    }

    private fun calculateStabilityScore(keypoints: List<PoseKeypoint>): Float {
        val visibleCount = keypoints.count { it.isVisible }
        return (visibleCount.toFloat() / keypoints.size.toFloat() * 100f).coerceIn(0f, 100f)
    }

    /**
     * Calculate angle between three points
     */
    private fun calculateAngle(
        keypoints: List<PoseKeypoint>,
        point1Type: KeypointType,
        point2Type: KeypointType,
        point3Type: KeypointType
    ): Float? {
        val point1 = keypoints.find { it.type == point1Type }
        val point2 = keypoints.find { it.type == point2Type }
        val point3 = keypoints.find { it.type == point3Type }

        if (point1 == null || point2 == null || point3 == null) {
            return null
        }

        if (!point1.isVisible || !point2.isVisible || !point3.isVisible) {
            return null
        }

        val angle1 = atan2(
            point1.position.y - point2.position.y,
            point1.position.x - point2.position.x
        )

        val angle2 = atan2(
            point3.position.y - point2.position.y,
            point3.position.x - point2.position.x
        )

        var angle = Math.toDegrees((angle2 - angle1).toDouble()).toFloat()

        // Normalize angle to 0-180 range
        angle = abs(angle)
        if (angle > 180) {
            angle = 360 - angle
        }

        return angle
    }

    /**
     * Calculate Euclidean distance between two points
     */
    private fun calculateDistance(x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x2 - x1
        val dy = y2 - y1
        return sqrt(dx * dx + dy * dy)
    }

    /**
     * Normalize keypoints relative to body size and position
     */
    private fun normalizeKeypoints(keypoints: List<PoseKeypoint>): List<PoseKeypoint> {
        if (keypoints.isEmpty()) return emptyList()

        // Find bounding box
        val visibleKeypoints = keypoints.filter { it.isVisible }
        if (visibleKeypoints.isEmpty()) return emptyList()

        val minX = visibleKeypoints.minOf { it.position.x }
        val maxX = visibleKeypoints.maxOf { it.position.x }
        val minY = visibleKeypoints.minOf { it.position.y }
        val maxY = visibleKeypoints.maxOf { it.position.y }

        val width = maxX - minX
        val height = maxY - minY

        if (width == 0f || height == 0f) return keypoints

        // Normalize to 0-1 range
        return keypoints.map { keypoint ->
            keypoint.copy(
                position = keypoint.position.copy(
                    x = (keypoint.position.x - minX) / width,
                    y = (keypoint.position.y - minY) / height
                )
            )
        }
    }

    /**
     * Get detailed feedback on pose differences
     */
    fun getDetailedFeedback(
        referencePose: List<PoseKeypoint>,
        currentPose: List<PoseKeypoint>
    ): List<String> {
        val feedback = mutableListOf<String>()

        val angleComparisons = listOf(
            AngleComparison("Left Elbow", KeypointType.LEFT_SHOULDER, KeypointType.LEFT_ELBOW, KeypointType.LEFT_WRIST),
            AngleComparison("Right Elbow", KeypointType.RIGHT_SHOULDER, KeypointType.RIGHT_ELBOW, KeypointType.RIGHT_WRIST),
            AngleComparison("Left Knee", KeypointType.LEFT_HIP, KeypointType.LEFT_KNEE, KeypointType.LEFT_ANKLE),
            AngleComparison("Right Knee", KeypointType.RIGHT_HIP, KeypointType.RIGHT_KNEE, KeypointType.RIGHT_ANKLE)
        )

        angleComparisons.forEach { comparison ->
            val refAngle = calculateAngle(
                referencePose,
                comparison.point1,
                comparison.point2,
                comparison.point3
            )

            val currAngle = calculateAngle(
                currentPose,
                comparison.point1,
                comparison.point2,
                comparison.point3
            )

            if (refAngle != null && currAngle != null) {
                val diff = abs(refAngle - currAngle)
                if (diff > ANGLE_THRESHOLD) {
                    val direction = if (currAngle > refAngle) "more" else "less"
                    feedback.add("${comparison.name} needs to bend $direction (${diff.toInt()}° difference)")
                }
            }
        }

        if (feedback.isEmpty()) {
            feedback.add("Great! Your pose matches the reference well.")
        }

        return feedback
    }

    /**
     * Check if a specific joint angle is correct
     */
    fun isAngleCorrect(
        referencePose: List<PoseKeypoint>,
        currentPose: List<PoseKeypoint>,
        point1: KeypointType,
        point2: KeypointType,
        point3: KeypointType
    ): Boolean {
        val refAngle = calculateAngle(referencePose, point1, point2, point3) ?: return false
        val currAngle = calculateAngle(currentPose, point1, point2, point3) ?: return false

        return abs(refAngle - currAngle) <= ANGLE_THRESHOLD
    }
}
