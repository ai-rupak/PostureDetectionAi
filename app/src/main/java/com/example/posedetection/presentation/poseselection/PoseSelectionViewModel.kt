package com.example.posedetection.presentation.poseselection

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.posedetection.data.local.EncryptedPreferences
import com.example.posedetection.data.model.DifficultyLevel
import com.example.posedetection.data.model.Pose
import com.example.posedetection.data.model.PoseCategory
import com.example.posedetection.repository.PoseRepository
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import timber.log.Timber

class PoseSelectionViewModel(
    private val poseRepository: PoseRepository,
    private val encryptedPreferences: EncryptedPreferences
) : ViewModel() {

    private val _poses = MutableLiveData<List<Pose>>()
    val poses: LiveData<List<Pose>> = _poses

    private val _filteredPoses = MutableLiveData<List<Pose>>()
    val filteredPoses: LiveData<List<Pose>> = _filteredPoses

    private val _selectedPose = MutableLiveData<Pose?>()
    val selectedPose: LiveData<Pose?> = _selectedPose

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private var currentCategory: PoseCategory? = null
    private var currentDifficulty: DifficultyLevel? = null

    init {
        loadPoses()
    }

    private fun loadPoses() {
        viewModelScope.launch {
            _loading.value = true
            try {
                // Initialize default poses if database is empty
                poseRepository.initializeDefaultPoses()

                // Observe all poses
                poseRepository.getAllPoses()
                    .catch { e ->
                        Timber.e(e, "Error loading poses")
                        _error.value = "Failed to load poses: ${e.message}"
                    }
                    .collect { poseList ->
                        _poses.value = poseList
                        applyFilters()
                        _loading.value = false
                    }
            } catch (e: Exception) {
                Timber.e(e, "Error initializing poses")
                _error.value = "Failed to initialize poses: ${e.message}"
                _loading.value = false
            }
        }
    }

    fun filterByCategory(category: PoseCategory?) {
        currentCategory = category
        applyFilters()
    }

    fun filterByDifficulty(difficulty: DifficultyLevel?) {
        currentDifficulty = difficulty
        applyFilters()
    }

    private fun applyFilters() {
        val allPoses = _poses.value ?: return
        var filtered = allPoses

        currentCategory?.let { category ->
            filtered = filtered.filter { it.category == category }
        }

        currentDifficulty?.let { difficulty ->
            filtered = filtered.filter { it.difficulty == difficulty }
        }

        _filteredPoses.value = filtered
    }

    fun selectPose(pose: Pose) {
        _selectedPose.value = pose
        encryptedPreferences.selectedPoseId = pose.id
    }

    fun clearFilters() {
        currentCategory = null
        currentDifficulty = null
        applyFilters()
    }
}
