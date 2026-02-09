package com.example.posedetection.ml

import com.example.posedetection.data.model.*
import kotlin.math.abs

class FeedbackEngine {

    fun generateFeedback(
        detectedKeypoints: List<PoseKeypoint>,
        expertKeypoints: List<PoseKeypoint>,
        comparisonResult: PostureComparator.ComparisonResult,
        poseName: String
    ): List<FeedbackMessage> {
        val feedbackMessages = mutableListOf<FeedbackMessage>()

        // Check overall pose quality
        when {
            comparisonResult.overallSimilarity >= 90f -> {
                feedbackMessages.add(
                    FeedbackMessage(
                        message = "Excellent form! Keep it up!",
                        severity = FeedbackSeverity.INFO,
                        bodyPart = BodyPart.FULL_BODY
                    )
                )
            }
            comparisonResult.overallSimilarity >= 75f -> {
                feedbackMessages.add(
                    FeedbackMessage(
                        message = "Good form! Minor adjustments needed.",
                        severity = FeedbackSeverity.INFO,
                        bodyPart = BodyPart.FULL_BODY
                    )
                )
            }
            comparisonResult.overallSimilarity >= 60f -> {
                feedbackMessages.add(
                    FeedbackMessage(
                        message = "Keep working on your form.",
                        severity = FeedbackSeverity.WARNING,
                        bodyPart = BodyPart.FULL_BODY
                    )
                )
            }
            else -> {
                feedbackMessages.add(
                    FeedbackMessage(
                        message = "Focus on proper alignment.",
                        severity = FeedbackSeverity.CRITICAL,
                        bodyPart = BodyPart.FULL_BODY
                    )
                )
            }
        }

        // Alignment feedback
        if (comparisonResult.alignmentScore < 70f) {
            feedbackMessages.addAll(generateAlignmentFeedback(detectedKeypoints))
        }

        // Angle-specific feedback
        feedbackMessages.addAll(generateAngleFeedback(comparisonResult.angleDeviations))

        // Keypoint-specific feedback
        feedbackMessages.addAll(
            generateKeypointFeedback(
                comparisonResult.keypointDeviations,
                detectedKeypoints,
                expertKeypoints
            )
        )

        // Pose-specific feedback
        feedbackMessages.addAll(generatePoseSpecificFeedback(poseName, detectedKeypoints, expertKeypoints))

        return feedbackMessages.take(5) // Limit to top 5 most important messages
    }

    private fun generateAlignmentFeedback(keypoints: List<PoseKeypoint>): List<FeedbackMessage> {
        val feedback = mutableListOf<FeedbackMessage>()

        val leftShoulder = keypoints.find { it.type == KeypointType.LEFT_SHOULDER }?.position
        val rightShoulder = keypoints.find { it.type == KeypointType.RIGHT_SHOULDER }?.position
        val leftHip = keypoints.find { it.type == KeypointType.LEFT_HIP }?.position
        val rightHip = keypoints.find { it.type == KeypointType.RIGHT_HIP }?.position

        // Check shoulder alignment
        if (leftShoulder != null && rightShoulder != null) {
            val shoulderDiff = abs(leftShoulder.y - rightShoulder.y)
            if (shoulderDiff > 0.05f) {
                val higherSide = if (leftShoulder.y < rightShoulder.y) "left" else "right"
                feedback.add(
                    FeedbackMessage(
                        message = "Level your shoulders - $higherSide shoulder is higher",
                        severity = FeedbackSeverity.WARNING,
                        bodyPart = BodyPart.SHOULDERS
                    )
                )
            }
        }

        // Check hip alignment
        if (leftHip != null && rightHip != null) {
            val hipDiff = abs(leftHip.y - rightHip.y)
            if (hipDiff > 0.05f) {
                val higherSide = if (leftHip.y < rightHip.y) "left" else "right"
                feedback.add(
                    FeedbackMessage(
                        message = "Level your hips - $higherSide hip is higher",
                        severity = FeedbackSeverity.WARNING,
                        bodyPart = BodyPart.HIPS
                    )
                )
            }
        }

        // Check spine alignment
        val nose = keypoints.find { it.type == KeypointType.NOSE }?.position
        val midHip = if (leftHip != null && rightHip != null) {
            Position3D((leftHip.x + rightHip.x) / 2, (leftHip.y + rightHip.y) / 2, 0f)
        } else null

        if (nose != null && midHip != null) {
            val spineDeviation = abs(nose.x - midHip.x)
            if (spineDeviation > 0.1f) {
                val direction = if (nose.x > midHip.x) "right" else "left"
                feedback.add(
                    FeedbackMessage(
                        message = "Straighten your spine - leaning to the $direction",
                        severity = FeedbackSeverity.CRITICAL,
                        bodyPart = BodyPart.SPINE
                    )
                )
            }
        }

        return feedback
    }

    private fun generateAngleFeedback(angleDeviations: Map<String, Float>): List<FeedbackMessage> {
        val feedback = mutableListOf<FeedbackMessage>()

        angleDeviations.forEach { (jointName, deviation) ->
            if (deviation > 15f) {
                val severity = when {
                    deviation > 30f -> FeedbackSeverity.CRITICAL
                    deviation > 20f -> FeedbackSeverity.WARNING
                    else -> FeedbackSeverity.INFO
                }

                val message = when (jointName) {
                    "left_elbow" -> "Adjust your left elbow angle"
                    "right_elbow" -> "Adjust your right elbow angle"
                    "left_knee" -> "Adjust your left knee bend"
                    "right_knee" -> "Adjust your right knee bend"
                    "left_hip" -> "Adjust your left hip position"
                    "right_hip" -> "Adjust your right hip position"
                    else -> "Adjust your $jointName position"
                }

                val bodyPart = when (jointName) {
                    "left_elbow" -> BodyPart.LEFT_ELBOW
                    "right_elbow" -> BodyPart.RIGHT_ELBOW
                    "left_knee" -> BodyPart.LEFT_KNEE
                    "right_knee" -> BodyPart.RIGHT_KNEE
                    else -> BodyPart.FULL_BODY
                }

                feedback.add(
                    FeedbackMessage(
                        message = message,
                        severity = severity,
                        bodyPart = bodyPart,
                        correctionAngle = deviation
                    )
                )
            }
        }

        return feedback
    }

    private fun generateKeypointFeedback(
        keypointDeviations: Map<KeypointType, Float>,
        detected: List<PoseKeypoint>,
        expert: List<PoseKeypoint>
    ): List<FeedbackMessage> {
        val feedback = mutableListOf<FeedbackMessage>()

        keypointDeviations.forEach { (keypointType, deviation) ->
            if (deviation > 0.1f) { // Significant deviation threshold
                val detectedKp = detected.find { it.type == keypointType }
                val expertKp = expert.find { it.type == keypointType }

                if (detectedKp != null && expertKp != null) {
                    val direction = getDirectionFeedback(detectedKp.position, expertKp.position)
                    val severity = when {
                        deviation > 0.2f -> FeedbackSeverity.CRITICAL
                        deviation > 0.15f -> FeedbackSeverity.WARNING
                        else -> FeedbackSeverity.INFO
                    }

                    val message = when (keypointType) {
                        KeypointType.LEFT_WRIST, KeypointType.RIGHT_WRIST ->
                            "Move your ${if (keypointType == KeypointType.LEFT_WRIST) "left" else "right"} wrist $direction"
                        KeypointType.LEFT_ELBOW, KeypointType.RIGHT_ELBOW ->
                            "Move your ${if (keypointType == KeypointType.LEFT_ELBOW) "left" else "right"} elbow $direction"
                        KeypointType.LEFT_KNEE, KeypointType.RIGHT_KNEE ->
                            "Move your ${if (keypointType == KeypointType.LEFT_KNEE) "left" else "right"} knee $direction"
                        KeypointType.LEFT_ANKLE, KeypointType.RIGHT_ANKLE ->
                            "Adjust your ${if (keypointType == KeypointType.LEFT_ANKLE) "left" else "right"} foot $direction"
                        else -> "Adjust your ${keypointType.name.lowercase().replace("_", " ")} $direction"
                    }

                    feedback.add(
                        FeedbackMessage(
                            message = message,
                            severity = severity,
                            bodyPart = mapKeypointToBodyPart(keypointType),
                            correctionDistance = deviation
                        )
                    )
                }
            }
        }

        return feedback.sortedByDescending { it.correctionDistance ?: 0f }
    }

    private fun generatePoseSpecificFeedback(
        poseName: String,
        detected: List<PoseKeypoint>,
        expert: List<PoseKeypoint>
    ): List<FeedbackMessage> {
        return when {
            poseName.contains("Mountain", ignoreCase = true) ->
                generateMountainPoseFeedback(detected)
            poseName.contains("Warrior", ignoreCase = true) ->
                generateWarriorPoseFeedback(detected)
            poseName.contains("Downward", ignoreCase = true) ->
                generateDownwardDogFeedback(detected)
            poseName.contains("Plank", ignoreCase = true) ->
                generatePlankPoseFeedback(detected)
            poseName.contains("Tree", ignoreCase = true) ->
                generateTreePoseFeedback(detected)
            else -> emptyList()
        }
    }

    private fun generateMountainPoseFeedback(keypoints: List<PoseKeypoint>): List<FeedbackMessage> {
        val feedback = mutableListOf<FeedbackMessage>()

        // Check feet position
        val leftAnkle = keypoints.find { it.type == KeypointType.LEFT_ANKLE }?.position
        val rightAnkle = keypoints.find { it.type == KeypointType.RIGHT_ANKLE }?.position

        if (leftAnkle != null && rightAnkle != null) {
            val feetDistance = abs(leftAnkle.x - rightAnkle.x)
            if (feetDistance > 0.15f) {
                feedback.add(
                    FeedbackMessage(
                        message = "Bring your feet closer together - hip-width apart",
                        severity = FeedbackSeverity.WARNING,
                        bodyPart = BodyPart.FEET
                    )
                )
            } else if (feetDistance < 0.05f) {
                feedback.add(
                    FeedbackMessage(
                        message = "Widen your stance slightly - feet should be hip-width apart",
                        severity = FeedbackSeverity.WARNING,
                        bodyPart = BodyPart.FEET
                    )
                )
            }
        }

        return feedback
    }

    private fun generateWarriorPoseFeedback(keypoints: List<PoseKeypoint>): List<FeedbackMessage> {
        val feedback = mutableListOf<FeedbackMessage>()

        // Check front knee alignment
        val rightKnee = keypoints.find { it.type == KeypointType.RIGHT_KNEE }?.position
        val rightAnkle = keypoints.find { it.type == KeypointType.RIGHT_ANKLE }?.position

        if (rightKnee != null && rightAnkle != null) {
            if (rightKnee.x > rightAnkle.x + 0.05f) {
                feedback.add(
                    FeedbackMessage(
                        message = "Don't let your front knee extend past your ankle",
                        severity = FeedbackSeverity.CRITICAL,
                        bodyPart = BodyPart.RIGHT_KNEE
                    )
                )
            }
        }

        // Check arms overhead
        val leftWrist = keypoints.find { it.type == KeypointType.LEFT_WRIST }?.position
        val rightWrist = keypoints.find { it.type == KeypointType.RIGHT_WRIST }?.position
        val nose = keypoints.find { it.type == KeypointType.NOSE }?.position

        if (leftWrist != null && rightWrist != null && nose != null) {
            if (leftWrist.y > nose.y || rightWrist.y > nose.y) {
                feedback.add(
                    FeedbackMessage(
                        message = "Raise your arms overhead",
                        severity = FeedbackSeverity.WARNING,
                        bodyPart = BodyPart.FULL_BODY
                    )
                )
            }
        }

        return feedback
    }

    private fun generateDownwardDogFeedback(keypoints: List<PoseKeypoint>): List<FeedbackMessage> {
        val feedback = mutableListOf<FeedbackMessage>()

        // Check hip height
        val leftHip = keypoints.find { it.type == KeypointType.LEFT_HIP }?.position
        val rightHip = keypoints.find { it.type == KeypointType.RIGHT_HIP }?.position
        val leftWrist = keypoints.find { it.type == KeypointType.LEFT_WRIST }?.position

        if (leftHip != null && rightHip != null && leftWrist != null) {
            val avgHipY = (leftHip.y + rightHip.y) / 2
            if (avgHipY > leftWrist.y) {
                feedback.add(
                    FeedbackMessage(
                        message = "Lift your hips higher to form an inverted V",
                        severity = FeedbackSeverity.WARNING,
                        bodyPart = BodyPart.HIPS
                    )
                )
            }
        }

        // Check straight arms
        val leftShoulder = keypoints.find { it.type == KeypointType.LEFT_SHOULDER }?.position
        val leftElbow = keypoints.find { it.type == KeypointType.LEFT_ELBOW }?.position

        if (leftShoulder != null && leftElbow != null && leftWrist != null) {
            val shoulderElbowDist = leftShoulder.distanceTo(leftElbow)
            val elbowWristDist = leftElbow.distanceTo(leftWrist)
            val shoulderWristDist = leftShoulder.distanceTo(leftWrist)

            // Check if elbow is bent (triangle inequality)
            if (shoulderElbowDist + elbowWristDist > shoulderWristDist * 1.1f) {
                feedback.add(
                    FeedbackMessage(
                        message = "Straighten your arms",
                        severity = FeedbackSeverity.WARNING,
                        bodyPart = BodyPart.LEFT_ARM
                    )
                )
            }
        }

        return feedback
    }

    private fun generatePlankPoseFeedback(keypoints: List<PoseKeypoint>): List<FeedbackMessage> {
        val feedback = mutableListOf<FeedbackMessage>()

        // Check body alignment (straight line)
        val nose = keypoints.find { it.type == KeypointType.NOSE }?.position
        val leftHip = keypoints.find { it.type == KeypointType.LEFT_HIP }?.position
        val rightHip = keypoints.find { it.type == KeypointType.RIGHT_HIP }?.position
        val leftAnkle = keypoints.find { it.type == KeypointType.LEFT_ANKLE }?.position

        if (nose != null && leftHip != null && rightHip != null && leftAnkle != null) {
            val avgHipY = (leftHip.y + rightHip.y) / 2

            // Check for sagging hips
            if (avgHipY > nose.y + 0.15f) {
                feedback.add(
                    FeedbackMessage(
                        message = "Lift your hips - don't let them sag",
                        severity = FeedbackSeverity.CRITICAL,
                        bodyPart = BodyPart.HIPS
                    )
                )
            }

            // Check for hips too high
            if (avgHipY < nose.y - 0.05f) {
                feedback.add(
                    FeedbackMessage(
                        message = "Lower your hips to form a straight line",
                        severity = FeedbackSeverity.WARNING,
                        bodyPart = BodyPart.HIPS
                    )
                )
            }
        }

        return feedback
    }

    private fun generateTreePoseFeedback(keypoints: List<PoseKeypoint>): List<FeedbackMessage> {
        val feedback = mutableListOf<FeedbackMessage>()

        // Check standing leg stability
        val leftAnkle = keypoints.find { it.type == KeypointType.LEFT_ANKLE }?.position
        val leftKnee = keypoints.find { it.type == KeypointType.LEFT_KNEE }?.position
        val leftHip = keypoints.find { it.type == KeypointType.LEFT_HIP }?.position

        if (leftAnkle != null && leftKnee != null && leftHip != null) {
            val kneeDeviation = abs(leftKnee.x - leftAnkle.x)
            if (kneeDeviation > 0.05f) {
                feedback.add(
                    FeedbackMessage(
                        message = "Keep your standing leg straight",
                        severity = FeedbackSeverity.WARNING,
                        bodyPart = BodyPart.LEFT_LEG
                    )
                )
            }
        }

        return feedback
    }

    private fun getDirectionFeedback(detected: Position3D, expert: Position3D): String {
        val dx = expert.x - detected.x
        val dy = expert.y - detected.y

        val horizontal = when {
            abs(dx) < 0.05f -> ""
            dx > 0 -> "right"
            else -> "left"
        }

        val vertical = when {
            abs(dy) < 0.05f -> ""
            dy > 0 -> "down"
            else -> "up"
        }

        return when {
            horizontal.isNotEmpty() && vertical.isNotEmpty() -> "$vertical and $horizontal"
            horizontal.isNotEmpty() -> "to the $horizontal"
            vertical.isNotEmpty() -> vertical
            else -> "slightly"
        }
    }

    private fun mapKeypointToBodyPart(keypointType: KeypointType): BodyPart {
        return when (keypointType) {
            KeypointType.NOSE -> BodyPart.HEAD
            KeypointType.LEFT_SHOULDER, KeypointType.RIGHT_SHOULDER -> BodyPart.SHOULDERS
            KeypointType.LEFT_ELBOW -> BodyPart.LEFT_ELBOW
            KeypointType.RIGHT_ELBOW -> BodyPart.RIGHT_ELBOW
            KeypointType.LEFT_WRIST -> BodyPart.LEFT_WRIST
            KeypointType.RIGHT_WRIST -> BodyPart.RIGHT_WRIST
            KeypointType.LEFT_HIP, KeypointType.RIGHT_HIP -> BodyPart.HIPS
            KeypointType.LEFT_KNEE -> BodyPart.LEFT_KNEE
            KeypointType.RIGHT_KNEE -> BodyPart.RIGHT_KNEE
            KeypointType.LEFT_ANKLE -> BodyPart.LEFT_ANKLE
            KeypointType.RIGHT_ANKLE -> BodyPart.RIGHT_ANKLE
            else -> BodyPart.FULL_BODY
        }
    }
}

