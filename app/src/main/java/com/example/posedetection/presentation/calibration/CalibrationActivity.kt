package com.example.posedetection.presentation.calibration

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import com.example.posedetection.data.model.Pose
import com.example.posedetection.databinding.ActivityCalibrationBinding
import com.example.posedetection.di.AppModule
import com.example.posedetection.presentation.livefeedback.LiveFeedbackActivity
import com.example.posedetection.ui.base.BaseActivity
import com.example.posedetection.utils.PermissionHelper

class CalibrationActivity : BaseActivity<ActivityCalibrationBinding>() {

    private val viewModel: CalibrationViewModel by viewModels {
        AppModule.provideViewModelFactory(this)
    }

    private lateinit var selectedPose: Pose

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCalibration()
        } else {
            showError("Camera permission is required for calibration")
        }
    }

    companion object {
        const val EXTRA_POSE = "extra_pose"
    }

    override fun getViewBinding(): ActivityCalibrationBinding {
        return ActivityCalibrationBinding.inflate(layoutInflater)
    }

    override fun setupViews() {
        selectedPose = intent.getParcelableExtra(EXTRA_POSE)
            ?: throw IllegalArgumentException("Pose is required")

        setupToolbar()
        setupButtons()
        updateInstructions()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Camera Setup"
            setDisplayHomeAsUpEnabled(true)
        }
    }

    private fun setupButtons() {
        binding.buttonStartCalibration.setOnClickListener {
            checkCameraPermissionAndStart()
        }

        binding.buttonSkipCalibration.setOnClickListener {
            viewModel.skipCalibration()
        }

        binding.buttonRetry.setOnClickListener {
            viewModel.retryCalibration()
        }

        binding.buttonContinue.setOnClickListener {
            navigateToLiveFeedback()
        }
    }

    private fun updateInstructions() {
        binding.textInstructions.text = """
            To get the best results:
            
            1. Position your device 6-8 feet away
            2. Ensure good lighting
            3. Stand in the center of the frame
            4. Make sure your full body is visible
            5. Stand in a neutral position
        """.trimIndent()
    }

    override fun observeData() {
        viewModel.calibrationState.observe(this) { state ->
            updateUIForState(state)
        }

        viewModel.countdown.observe(this) { count ->
            binding.textCountdown.text = count.toString()
        }

        viewModel.calibrationData.observe(this) { data ->
            if (data.isCalibrated) {
                binding.textCalibrationResult.text = """
                    Calibration Complete!
                    
                    Height: ${data.height.toInt()} cm
                    Camera Distance: ${data.cameraDistance.toInt()} cm
                """.trimIndent()
            }
        }
    }

    private fun updateUIForState(state: CalibrationViewModel.CalibrationState) {
        when (state) {
            CalibrationViewModel.CalibrationState.INITIAL -> {
                binding.layoutInitial.visibility = View.VISIBLE
                binding.layoutCountdown.visibility = View.GONE
                binding.layoutCapturing.visibility = View.GONE
                binding.layoutProcessing.visibility = View.GONE
                binding.layoutCompleted.visibility = View.GONE
                binding.layoutError.visibility = View.GONE
            }
            CalibrationViewModel.CalibrationState.COUNTDOWN -> {
                binding.layoutInitial.visibility = View.GONE
                binding.layoutCountdown.visibility = View.VISIBLE
                binding.layoutCapturing.visibility = View.GONE
                binding.layoutProcessing.visibility = View.GONE
                binding.layoutCompleted.visibility = View.GONE
                binding.layoutError.visibility = View.GONE
            }
            CalibrationViewModel.CalibrationState.CAPTURING -> {
                binding.layoutInitial.visibility = View.GONE
                binding.layoutCountdown.visibility = View.GONE
                binding.layoutCapturing.visibility = View.VISIBLE
                binding.layoutProcessing.visibility = View.GONE
                binding.layoutCompleted.visibility = View.GONE
                binding.layoutError.visibility = View.GONE
            }
            CalibrationViewModel.CalibrationState.PROCESSING -> {
                binding.layoutInitial.visibility = View.GONE
                binding.layoutCountdown.visibility = View.GONE
                binding.layoutCapturing.visibility = View.GONE
                binding.layoutProcessing.visibility = View.VISIBLE
                binding.layoutCompleted.visibility = View.GONE
                binding.layoutError.visibility = View.GONE
            }
            CalibrationViewModel.CalibrationState.COMPLETED,
            CalibrationViewModel.CalibrationState.SKIPPED -> {
                binding.layoutInitial.visibility = View.GONE
                binding.layoutCountdown.visibility = View.GONE
                binding.layoutCapturing.visibility = View.GONE
                binding.layoutProcessing.visibility = View.GONE
                binding.layoutCompleted.visibility = View.VISIBLE
                binding.layoutError.visibility = View.GONE
            }
            CalibrationViewModel.CalibrationState.ERROR -> {
                binding.layoutInitial.visibility = View.GONE
                binding.layoutCountdown.visibility = View.GONE
                binding.layoutCapturing.visibility = View.GONE
                binding.layoutProcessing.visibility = View.GONE
                binding.layoutCompleted.visibility = View.GONE
                binding.layoutError.visibility = View.VISIBLE
            }
        }
    }

    private fun checkCameraPermissionAndStart() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                startCalibration()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                showError("Camera permission is needed for calibration")
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun startCalibration() {
        viewModel.startCalibration()
    }

    private fun navigateToLiveFeedback() {
        val intent = Intent(this, LiveFeedbackActivity::class.java).apply {
            putExtra(LiveFeedbackActivity.EXTRA_POSE, selectedPose)
        }
        startActivity(intent)
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
