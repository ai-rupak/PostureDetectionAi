package com.example.posedetection.presentation.livefeedback

import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.viewModels
import androidx.camera.view.PreviewView
import androidx.lifecycle.lifecycleScope
import com.example.posedetection.R
import com.example.posedetection.data.model.FeedbackSeverity
import com.example.posedetection.data.model.Pose
import com.example.posedetection.databinding.ActivityLiveFeedbackBinding
import com.example.posedetection.di.AppModule
import com.example.posedetection.ui.base.BaseActivity
import com.example.posedetection.utils.CameraHelper
import com.example.posedetection.utils.PermissionHelper
import kotlinx.coroutines.launch
import timber.log.Timber

class LiveFeedbackActivity : BaseActivity<ActivityLiveFeedbackBinding>() {

    private val viewModel: LiveFeedbackViewModel by viewModels {
        AppModule.provideViewModelFactory(this)
    }

    private lateinit var cameraHelper: CameraHelper
    private lateinit var selectedPose: Pose

    companion object {
        const val EXTRA_POSE = "extra_pose"
        private const val CAMERA_PERMISSION_CODE = 101
    }

    override fun getViewBinding(): ActivityLiveFeedbackBinding {
        return ActivityLiveFeedbackBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep screen on during practice
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun setupViews() {
        selectedPose = intent.getParcelableExtra(EXTRA_POSE)
            ?: throw IllegalArgumentException("Pose is required")

        viewModel.loadPose(selectedPose.id)

        setupCamera()
        setupControls()
        setupOverlay()
    }

    private fun setupCamera() {
        cameraHelper = CameraHelper(this)

        if (PermissionHelper.hasCameraPermission(this)) {
            startCamera()
        } else {
            PermissionHelper.requestCameraPermission(this, CAMERA_PERMISSION_CODE)
        }
    }

    private fun startCamera() {
        lifecycleScope.launch {
            val success = cameraHelper.startCamera(
                lifecycleOwner = this@LiveFeedbackActivity,
                previewView = binding.previewView,
                onFrameAnalyzed = { bitmap ->
                    handleFrame(bitmap)
                }
            )

            if (!success) {
                showError("Failed to start camera")
            } else {
                viewModel.startSession()
            }
        }
    }

    private fun handleFrame(bitmap: Bitmap) {
        viewModel.analyzeFrame(bitmap)
    }

    private fun setupControls() {
        binding.buttonPause.setOnClickListener {
            if (binding.buttonPause.text == "Pause") {
                viewModel.pauseSession()
                binding.buttonPause.text = "Resume"
                binding.buttonPause.setIconResource(R.drawable.ic_play)
            } else {
                viewModel.resumeSession()
                binding.buttonPause.text = "Pause"
                binding.buttonPause.setIconResource(R.drawable.ic_pause)
            }
        }

        binding.buttonStop.setOnClickListener {
            showSessionSummary()
        }

        binding.buttonToggleOverlay.setOnClickListener {
            binding.poseOverlayView.visibility = if (binding.poseOverlayView.visibility == View.VISIBLE) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
    }

    private fun setupOverlay() {
        binding.poseOverlayView.setTargetPose(selectedPose)
    }

    override fun observeData() {
        viewModel.currentPose.observe(this) { pose ->
            pose?.let {
                binding.textPoseName.text = it.name
            }
        }

        viewModel.detectedKeypoints.observe(this) { keypoints ->
            binding.poseOverlayView.updateKeypoints(keypoints)
        }

        viewModel.feedbackMessages.observe(this) { messages ->
            updateFeedbackDisplay(messages)
        }

        viewModel.overallScore.observe(this) { score ->
            binding.progressScore.progress = score.toInt()
            binding.textScore.text = "${score.toInt()}%"

            val scoreColor = when {
                score >= 90f -> R.color.score_excellent
                score >= 75f -> R.color.score_good
                score >= 60f -> R.color.score_fair
                else -> R.color.score_poor
            }
            binding.textScore.setTextColor(getColor(scoreColor))
        }

        viewModel.alignmentScore.observe(this) { score ->
            binding.progressAlignment.progress = score.toInt()
        }

        viewModel.stabilityScore.observe(this) { score ->
            binding.progressStability.progress = score.toInt()
        }

        viewModel.isCorrectPose.observe(this) { isCorrect ->
            binding.iconPoseStatus.setImageResource(
                if (isCorrect) R.drawable.ic_check_circle else R.drawable.ic_warning
            )
            binding.iconPoseStatus.setColorFilter(
                getColor(if (isCorrect) R.color.success else R.color.warning)
            )
        }

        viewModel.sessionDuration.observe(this) { duration ->
            val minutes = duration / 60
            val seconds = duration % 60
            binding.textDuration.text = String.format("%02d:%02d", minutes, seconds)
        }

        viewModel.error.observe(this) { error ->
            error?.let { showError(it) }
        }
    }

    private fun updateFeedbackDisplay(messages: List<com.example.posedetection.data.model.FeedbackMessage>) {
        if (messages.isEmpty()) {
            binding.layoutFeedback.visibility = View.GONE
            return
        }

        binding.layoutFeedback.visibility = View.VISIBLE

        // Display top 3 messages
        val topMessages = messages.take(3)

        binding.textFeedback1.visibility = View.GONE
        binding.textFeedback2.visibility = View.GONE
        binding.textFeedback3.visibility = View.GONE

        topMessages.forEachIndexed { index, message ->
            val textView = when (index) {
                0 -> binding.textFeedback1
                1 -> binding.textFeedback2
                2 -> binding.textFeedback3
                else -> return@forEachIndexed
            }

            textView.visibility = View.VISIBLE
            textView.text = message.message

            val textColor = when (message.severity) {
                FeedbackSeverity.INFO -> R.color.feedback_info
                FeedbackSeverity.WARNING -> R.color.feedback_warning
                FeedbackSeverity.CRITICAL -> R.color.feedback_critical
            }
            textView.setTextColor(getColor(textColor))
        }
    }

    private fun showSessionSummary() {
        viewModel.stopSession()

        val dialog = SessionSummaryDialog.newInstance(
            duration = viewModel.sessionDuration.value ?: 0,
            averageScore = viewModel.overallScore.value ?: 0f,
            poseName = selectedPose.name
        )
        dialog.show(supportFragmentManager, "SessionSummaryDialog")

        dialog.setOnDismissListener {
            finish()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                startCamera()
            } else {
                showError("Camera permission is required")
                finish()
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.pauseSession()
    }

    override fun onResume() {
        super.onResume()
        if (PermissionHelper.hasCameraPermission(this)) {
            viewModel.resumeSession()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraHelper.stopCamera()
        viewModel.stopSession()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }
}
