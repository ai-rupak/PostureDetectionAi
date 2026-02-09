package com.example.posedetection.presentation.livefeedback

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.posedetection.data.local.EncryptedPreferences
import com.example.posedetection.data.model.FeedbackMessage
import com.example.posedetection.data.model.Pose
import com.example.posedetection.data.model.PoseKeypoint
import com.example.posedetection.domain.model.PoseAnalysisResult
import com.example.posedetection.ml.PoseEstimator
import com.example.posedetection.repository.PoseRepository
import com.example.posedetection.utils.Constants
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber

class LiveFeedbackViewModel(
    private val poseRepository: PoseRepository,
    private val poseEstimator: PoseEstimator,
    private val encryptedPreferences: EncryptedPreferences
) : ViewModel() {

    private val _currentPose = MutableLiveData<Pose?>()
    val currentPose: LiveData<Pose?> = _currentPose

    private val _detectedKeypoints = MutableLiveData<List<PoseKeypoint>>()
    val detectedKeypoints: LiveData<List<PoseKeypoint>> = _detectedKeypoints

    private val _feedbackMessages = MutableLiveData<List<FeedbackMessage>>()
    val feedbackMessages: LiveData<List<FeedbackMessage>> = _feedbackMessages

    private val _overallScore = MutableLiveData<Float>()
    val overallScore: LiveData<Float> = _overallScore

    private val _alignmentScore = MutableLiveData<Float>()
    val alignmentScore: LiveData<Float> = _alignmentScore

    private val _stabilityScore = MutableLiveData<Float>()
    val stabilityScore: LiveData<Float> = _stabilityScore

    private val _isCorrectPose = MutableLiveData<Boolean>()
    val isCorrectPose: LiveData<Boolean> = _isCorrectPose

    private val _sessionDuration = MutableLiveData<Int>()
    val sessionDuration: LiveData<Int> = _sessionDuration

    private val _isProcessing = MutableLiveData<Boolean>()
    val isProcessing: LiveData<Boolean> = _isProcessing

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var analysisJob: Job? = null
    private var timerJob: Job? = null
    private var sessionStartTime: Long = 0
    private var isPaused = false

    fun loadPose(poseId: String) {
        viewModelScope.launch {
            try {
                val pose = poseRepository.getPoseById(poseId)
                _currentPose.value = pose
            } catch (e: Exception) {
                Timber.e(e, "Error loading pose")
                _error.value = "Failed to load pose"
            }
        }
    }

    fun startSession() {
        sessionStartTime = System.currentTimeMillis()
        isPaused = false
        startTimer()
    }

    fun pauseSession() {
        isPaused = true
        timerJob?.cancel()
        analysisJob?.cancel()
    }

    fun resumeSession() {
        isPaused = false
        startTimer()
    }

    fun stopSession() {
        isPaused = true
        timerJob?.cancel()
        analysisJob?.cancel()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (!isPaused) {
                val duration = ((System.currentTimeMillis() - sessionStartTime) / 1000).toInt()
                _sessionDuration.value = duration
                delay(1000)
            }
        }
    }

    fun analyzeFrame(bitmap: Bitmap) {
        if (isPaused || _isProcessing.value == true) return

        val pose = _currentPose.value ?: return

        analysisJob?.cancel()
        analysisJob = viewModelScope.launch {
            try {
                _isProcessing.value = true

                val result = poseEstimator.analyzePose(bitmap, pose)

                _detectedKeypoints.value = result.detectedKeypoints
                _feedbackMessages.value = result.feedbackMessages
                _overallScore.value = result.overallScore
                _alignmentScore.value = result.alignmentScore
                _stabilityScore.value = result.stabilityScore
                _isCorrectPose.value = result.isCorrectPose

                Timber.d("Analysis complete: Score=${result.overallScore}, Time=${result.processingTimeMs}ms")

            } catch (e: Exception) {
                Timber.e(e, "Error analyzing frame")
                _error.value = "Analysis error: ${e.message}"
            } finally {
                _isProcessing.value = false
                delay(Constants.POSE_DETECTION_INTERVAL_MS)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        analysisJob?.cancel()
        timerJob?.cancel()
        poseEstimator.release()
    }
}
