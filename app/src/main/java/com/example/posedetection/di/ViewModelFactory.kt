package com.example.posedetection.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.posedetection.data.local.EncryptedPreferences
import com.example.posedetection.ml.PoseEstimator
import com.example.posedetection.presentation.calibration.CalibrationViewModel
import com.example.posedetection.presentation.livefeedback.LiveFeedbackViewModel
import com.example.posedetection.presentation.poseselection.PoseSelectionViewModel
import com.example.posedetection.repository.PoseRepository

class ViewModelFactory(
    private val poseRepository: PoseRepository,
    private val poseEstimator: PoseEstimator,
    private val encryptedPreferences: EncryptedPreferences
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(PoseSelectionViewModel::class.java) -> {
                PoseSelectionViewModel(poseRepository, encryptedPreferences) as T
            }
            modelClass.isAssignableFrom(CalibrationViewModel::class.java) -> {
                CalibrationViewModel(encryptedPreferences) as T
            }
            modelClass.isAssignableFrom(LiveFeedbackViewModel::class.java) -> {
                LiveFeedbackViewModel(poseRepository, poseEstimator, encryptedPreferences) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
