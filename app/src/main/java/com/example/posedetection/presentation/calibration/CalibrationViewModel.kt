package com.example.posedetection.presentation.calibration

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.posedetection.data.local.EncryptedPreferences
import com.example.posedetection.data.model.CalibrationData
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

class CalibrationViewModel(
    private val encryptedPreferences: EncryptedPreferences
) : ViewModel() {

    private val _calibrationState = MutableLiveData<CalibrationState>()
    val calibrationState: LiveData<CalibrationState> = _calibrationState

    private val _countdown = MutableLiveData<Int>()
    val countdown: LiveData<Int> = _countdown

    private val _calibrationData = MutableLiveData<CalibrationData>()
    val calibrationData: LiveData<CalibrationData> = _calibrationData

    init {
        _calibrationState.value = CalibrationState.INITIAL
        loadExistingCalibration()
    }

    private fun loadExistingCalibration() {
        encryptedPreferences.calibrationData?.let {
            _calibrationData.value = it
        }
    }

    fun startCalibration() {
        viewModelScope.launch {
            _calibrationState.value = CalibrationState.COUNTDOWN

            for (i in 3 downTo 1) {
                _countdown.value = i
                delay(1000)
            }

            _calibrationState.value = CalibrationState.CAPTURING
            delay(2000) // Simulate capture time

            _calibrationState.value = CalibrationState.PROCESSING
            delay(1000) // Simulate processing

            completeCalibration()
        }
    }

    private fun completeCalibration() {
        try {
            // In a real implementation, this would use actual measurements
            val calibrationData = CalibrationData(
                userId = encryptedPreferences.userId.ifEmpty { generateUserId() },
                height = 170f,
                armSpan = 170f,
                shoulderWidth = 45f,
                legLength = 90f,
                cameraDistance = 200f,
                cameraAngle = 0f,
                isCalibrated = true
            )

            encryptedPreferences.calibrationData = calibrationData
            encryptedPreferences.userId = calibrationData.userId

            _calibrationData.value = calibrationData
            _calibrationState.value = CalibrationState.COMPLETED

            Timber.d("Calibration completed successfully")
        } catch (e: Exception) {
            Timber.e(e, "Calibration failed")
            _calibrationState.value = CalibrationState.ERROR
        }
    }

    fun skipCalibration() {
        val defaultCalibration = CalibrationData.default().copy(
            userId = encryptedPreferences.userId.ifEmpty { generateUserId() }
        )
        encryptedPreferences.calibrationData = defaultCalibration
        encryptedPreferences.userId = defaultCalibration.userId
        _calibrationData.value = defaultCalibration
        _calibrationState.value = CalibrationState.SKIPPED
    }

    fun retryCalibration() {
        _calibrationState.value = CalibrationState.INITIAL
    }

    private fun generateUserId(): String {
        return "user_${System.currentTimeMillis()}"
    }

    enum class CalibrationState {
        INITIAL,
        COUNTDOWN,
        CAPTURING,
        PROCESSING,
        COMPLETED,
        SKIPPED,
        ERROR
    }
}
