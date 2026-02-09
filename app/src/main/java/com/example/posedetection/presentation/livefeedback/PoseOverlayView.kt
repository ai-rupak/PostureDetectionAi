package com.example.posedetection.presentation.livefeedback

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import com.example.posedetection.data.model.KeypointType
import com.example.posedetection.data.model.Pose
import com.example.posedetection.data.model.PoseKeypoint
import com.example.posedetection.utils.Constants

class PoseOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var detectedKeypoints: List<PoseKeypoint> = emptyList()
    private var targetPose: Pose? = null

    private val keypointPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.FILL
        strokeWidth = Constants.KEYPOINT_RADIUS
        isAntiAlias = true
    }

    private val skeletonPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = Constants.SKELETON_LINE_WIDTH
        isAntiAlias = true
    }

    private val expertPaint = Paint().apply {
        color = Color.parseColor("#80FFFFFF")
        style = Paint.Style.STROKE
        strokeWidth = Constants.SKELETON_LINE_WIDTH / 2
        isAntiAlias = true
    }

    private val connections = listOf(
        // Head
        Pair(KeypointType.LEFT_EAR, KeypointType.LEFT_EYE),
        Pair(KeypointType.LEFT_EYE, KeypointType.NOSE),
        Pair(KeypointType.NOSE, KeypointType.RIGHT_EYE),
        Pair(KeypointType.RIGHT_EYE, KeypointType.RIGHT_EAR),

        // Torso
        Pair(KeypointType.LEFT_SHOULDER, KeypointType.RIGHT_SHOULDER),
        Pair(KeypointType.LEFT_SHOULDER, KeypointType.LEFT_HIP),
        Pair(KeypointType.RIGHT_SHOULDER, KeypointType.RIGHT_HIP),
        Pair(KeypointType.LEFT_HIP, KeypointType.RIGHT_HIP),

        // Left Arm
        Pair(KeypointType.LEFT_SHOULDER, KeypointType.LEFT_ELBOW),
        Pair(KeypointType.LEFT_ELBOW, KeypointType.LEFT_WRIST),

        // Right Arm
        Pair(KeypointType.RIGHT_SHOULDER, KeypointType.RIGHT_ELBOW),
        Pair(KeypointType.RIGHT_ELBOW, KeypointType.RIGHT_WRIST),

        // Left Leg
        Pair(KeypointType.LEFT_HIP, KeypointType.LEFT_KNEE),
        Pair(KeypointType.LEFT_KNEE, KeypointType.LEFT_ANKLE),

        // Right Leg
        Pair(KeypointType.RIGHT_HIP, KeypointType.RIGHT_KNEE),
        Pair(KeypointType.RIGHT_KNEE, KeypointType.RIGHT_ANKLE)
    )

    fun setTargetPose(pose: Pose) {
        targetPose = pose
        invalidate()
    }

    fun updateKeypoints(keypoints: List<PoseKeypoint>) {
        detectedKeypoints = keypoints
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw expert pose overlay (semi-transparent)
        targetPose?.expertKeypoints?.let { expertKeypoints ->
            drawSkeleton(canvas, expertKeypoints, expertPaint)
        }

        // Draw detected pose
        if (detectedKeypoints.isNotEmpty()) {
            drawSkeleton(canvas, detectedKeypoints, skeletonPaint)
            drawKeypoints(canvas, detectedKeypoints)
        }
    }

    private fun drawSkeleton(canvas: Canvas, keypoints: List<PoseKeypoint>, paint: Paint) {
        connections.forEach { (startType, endType) ->
            val start = keypoints.find { it.type == startType && it.isVisible }
            val end = keypoints.find { it.type == endType && it.isVisible }

            if (start != null && end != null) {
                val startX = start.position.x * width
                val startY = start.position.y * height
                val endX = end.position.x * width
                val endY = end.position.y * height

                canvas.drawLine(startX, startY, endX, endY, paint)
            }
        }
    }

    private fun drawKeypoints(canvas: Canvas, keypoints: List<PoseKeypoint>) {
        keypoints.forEach { keypoint ->
            if (keypoint.isVisible) {
                val x = keypoint.position.x * width
                val y = keypoint.position.y * height

                // Color based on confidence
                keypointPaint.color = when {
                    keypoint.confidence > 0.8f -> Color.GREEN
                    keypoint.confidence > 0.5f -> Color.YELLOW
                    else -> Color.RED
                }

                canvas.drawCircle(x, y, Constants.KEYPOINT_RADIUS, keypointPaint)
            }
        }
    }
}
