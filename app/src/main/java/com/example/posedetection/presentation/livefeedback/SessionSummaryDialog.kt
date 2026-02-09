package com.example.posedetection.presentation.livefeedback

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.example.posedetection.R
import com.example.posedetection.databinding.DialogSessionSummaryBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SessionSummaryDialog : DialogFragment() {

    private var _binding: DialogSessionSummaryBinding? = null
    private val binding get() = _binding!!

    private var onDismissListener: (() -> Unit)? = null

    companion object {
        private const val ARG_DURATION = "duration"
        private const val ARG_SCORE = "score"
        private const val ARG_POSE_NAME = "pose_name"

        fun newInstance(duration: Int, averageScore: Float, poseName: String): SessionSummaryDialog {
            return SessionSummaryDialog().apply {
                arguments = Bundle().apply {
                    putInt(ARG_DURATION, duration)
                    putFloat(ARG_SCORE, averageScore)
                    putString(ARG_POSE_NAME, poseName)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogSessionSummaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val duration = arguments?.getInt(ARG_DURATION) ?: 0
        val score = arguments?.getFloat(ARG_SCORE) ?: 0f
        val poseName = arguments?.getString(ARG_POSE_NAME) ?: ""

        setupViews(duration, score, poseName)
    }

    private fun setupViews(duration: Int, score: Float, poseName: String) {
        binding.apply {
            textPoseName.text = poseName

            val minutes = duration / 60
            val seconds = duration % 60
            textDuration.text = String.format("%02d:%02d", minutes, seconds)

            textAverageScore.text = "${score.toInt()}%"
            progressAverageScore.progress = score.toInt()

            val performance = when {
                score >= 90f -> "Excellent!"
                score >= 75f -> "Great job!"
                score >= 60f -> "Good effort!"
                else -> "Keep practicing!"
            }
            textPerformance.text = performance

            val scoreColor = when {
                score >= 90f -> R.color.score_excellent
                score >= 75f -> R.color.score_good
                score >= 60f -> R.color.score_fair
                else -> R.color.score_poor
            }
            textAverageScore.setTextColor(requireContext().getColor(scoreColor))

            buttonDone.setOnClickListener {
                dismiss()
            }
        }
    }

    fun setOnDismissListener(listener: () -> Unit) {
        onDismissListener = listener
    }

    override fun onDismiss(dialog: android.content.DialogInterface) {
        super.onDismiss(dialog)
        onDismissListener?.invoke()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
