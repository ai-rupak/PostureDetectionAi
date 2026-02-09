package com.example.posedetection.presentation.poseselection

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.posedetection.data.model.DifficultyLevel
import com.example.posedetection.data.model.Pose
import com.example.posedetection.data.model.PoseCategory
import com.example.posedetection.databinding.ActivityPoseSelectionBinding
import com.example.posedetection.di.AppModule
import com.example.posedetection.presentation.calibration.CalibrationActivity
import com.example.posedetection.ui.base.BaseActivity
import com.google.android.material.chip.Chip

class PoseSelectionActivity : BaseActivity<ActivityPoseSelectionBinding>() {

    private val viewModel: PoseSelectionViewModel by viewModels {
        AppModule.provideViewModelFactory(this)
    }

    private lateinit var poseAdapter: PoseAdapter

    override fun getViewBinding(): ActivityPoseSelectionBinding {
        return ActivityPoseSelectionBinding.inflate(layoutInflater)
    }

    override fun setupViews() {
        setupToolbar()
        setupRecyclerView()
        setupFilters()
        setupButtons()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Select Your Pose"
    }

    private fun setupRecyclerView() {
        poseAdapter = PoseAdapter { pose ->
            viewModel.selectPose(pose)
            showPoseDetails(pose)
        }

        binding.recyclerViewPoses.apply {
            layoutManager = GridLayoutManager(this@PoseSelectionActivity, 2)
            adapter = poseAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupFilters() {
        // Category filters
        binding.chipGroupCategory.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) {
                viewModel.filterByCategory(null)
            } else {
                val checkedChip = group.findViewById<Chip>(checkedIds[0])
                val category = when (checkedChip.text.toString()) {
                    "Standing" -> PoseCategory.STANDING
                    "Sitting" -> PoseCategory.SITTING
                    "Lying" -> PoseCategory.LYING
                    "Balance" -> PoseCategory.BALANCE
                    "Flexibility" -> PoseCategory.FLEXIBILITY
                    "Strength" -> PoseCategory.STRENGTH
                    else -> null
                }
                viewModel.filterByCategory(category)
            }
        }

        // Difficulty filters
        binding.chipGroupDifficulty.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) {
                viewModel.filterByDifficulty(null)
            } else {
                val checkedChip = group.findViewById<Chip>(checkedIds[0])
                val difficulty = when (checkedChip.text.toString()) {
                    "Beginner" -> DifficultyLevel.BEGINNER
                    "Intermediate" -> DifficultyLevel.INTERMEDIATE
                    "Advanced" -> DifficultyLevel.ADVANCED
                    else -> null
                }
                viewModel.filterByDifficulty(difficulty)
            }
        }

        // Clear filters button
        binding.buttonClearFilters.setOnClickListener {
            binding.chipGroupCategory.clearCheck()
            binding.chipGroupDifficulty.clearCheck()
            viewModel.clearFilters()
        }
    }

    private fun setupButtons() {
        binding.buttonStartPractice.setOnClickListener {
            viewModel.selectedPose.value?.let { pose ->
                navigateToCalibration(pose)
            } ?: run {
                showError("Please select a pose first")
            }
        }
    }

    override fun observeData() {
        viewModel.filteredPoses.observe(this) { poses ->
            poseAdapter.submitList(poses)
            binding.textEmptyState.visibility = if (poses.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.selectedPose.observe(this) { pose ->
            binding.buttonStartPractice.isEnabled = pose != null
            pose?.let {
                binding.textSelectedPose.text = "Selected: ${it.name}"
                binding.textSelectedPose.visibility = View.VISIBLE
            } ?: run {
                binding.textSelectedPose.visibility = View.GONE
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.recyclerViewPoses.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.error.observe(this) { error ->
            error?.let { showError(it) }
        }
    }

    private fun showPoseDetails(pose: Pose) {
        val dialog = PoseDetailsBottomSheet.newInstance(pose)
        dialog.show(supportFragmentManager, "PoseDetailsBottomSheet")
    }

    private fun navigateToCalibration(pose: Pose) {
        val intent = Intent(this, CalibrationActivity::class.java).apply {
            putExtra(CalibrationActivity.EXTRA_POSE, pose)
        }
        startActivity(intent)
    }
}
