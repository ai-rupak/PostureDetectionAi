package com.example.posedetection.presentation.poseselection

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.posedetection.data.model.Pose
import com.example.posedetection.databinding.BottomSheetPoseDetailsBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class PoseDetailsBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetPoseDetailsBinding? = null
    private val binding get() = _binding!!

    private lateinit var pose: Pose

    companion object {
        private const val ARG_POSE = "pose"

        fun newInstance(pose: Pose): PoseDetailsBottomSheet {
            return PoseDetailsBottomSheet().apply {
                arguments = Bundle().apply {
                    putParcelable(ARG_POSE, pose)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pose = arguments?.getParcelable(ARG_POSE) ?: throw IllegalArgumentException("Pose is required")
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetPoseDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
    }

    private fun setupViews() {
        binding.apply {
            textPoseName.text = pose.name
            textPoseDescription.text = pose.description
            textPoseDifficulty.text = "Difficulty: ${pose.difficulty.name}"
            textPoseCategory.text = "Category: ${pose.category.name}"
            textPoseDuration.text = "Duration: ${pose.duration} seconds"

            // Instructions
            if (pose.instructions.isNotEmpty()) {
                textInstructions.text = pose.instructions.joinToString("\n") { "• $it" }
            }

            // Benefits
            if (pose.benefits.isNotEmpty()) {
                textBenefits.text = pose.benefits.joinToString("\n") { "• $it" }
            }

            // Common Mistakes
            if (pose.commonMistakes.isNotEmpty()) {
                textCommonMistakes.text = pose.commonMistakes.joinToString("\n") { "• $it" }
            }

            buttonClose.setOnClickListener {
                dismiss()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
